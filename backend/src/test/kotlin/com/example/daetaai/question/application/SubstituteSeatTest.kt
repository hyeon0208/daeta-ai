package com.example.daetaai.question.application

import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.without
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import java.time.Duration
import java.time.Instant

class SubstituteSeatTest : BaseQuestionTest() {
    init {
        given("대타가 자리에 서면") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            val dueAt = clock.instant() + Duration.ofMinutes(10)

            then("답할 시각은 대타에게만 보이고 다시 불러도 늘어나지 않는다") {
                clock.advance(Duration.ofMinutes(1))
                Instant.parse(branch.claim(branch.substitute, questionId).read("$.answerDueAt")) shouldBe dueAt
                Instant.parse(branch.question(branch.substitute, questionId).read("$.answerDueAt")) shouldBe dueAt
                (branch.members - branch.substitute).forEach {
                    branch.question(it, questionId).read<String?>("$.answerDueAt") shouldBe null
                }
            }

            then("받을 수 없는 답은 거절하고 자리는 그대로다") {
                listOf("010-1234-5678", "minji@mail.com", "990101-2345678", "가".repeat(1000) + " 01012345678").forEach {
                    withClue(it) { branch.answer(branch.substitute, questionId, it).shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED") }
                }
                listOf(null, "", " \n ", "\u3164", "가".repeat(1001), "끝\u0000").forEach {
                    withClue(it) { branch.answer(branch.substitute, questionId, it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                branch.question(branch.substitute, questionId).read<Boolean>("$.viewer.writing") shouldBe true
            }

            then("대타가 아니면 답할 수 없다") {
                (branch.members - branch.substitute).forEach { branch.answer(it, questionId).shouldRefuse(409, "SEAT_LOST") }
                branch.status(questionId) shouldBe "ANSWERING"
            }
        }

        given("대타가 선 지 9분 59초에 낸") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            clock.advance(Duration.ofMinutes(10).minusSeconds(1))
            val text = "이불부터 개.\n밥은 먹었니? ".padEnd(1000, '가')
            val answer = branch.answer(branch.substitute, questionId, text)

            then("답은 받고, 모두에게 보인다") {
                answer.status shouldBe 200
                answer.read<String>("$.status") shouldBe "GUESSING"
                branch.members.forEach { branch.question(it, questionId).read<String>("$.answerText") shouldBe text }
            }

            then("그 뒤에는 누가 불러도 단계가 바뀌었다고 답한다") {
                branch.members.forEach { branch.answer(it, questionId).shouldRefuse(409, "STATUS_CHANGED") }
                branch.question(branch.asker, questionId).read<String>("$.answerText") shouldBe text
            }
        }

        given("대타가 선 지 정확히 10분이 되면") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            clock.advance(Duration.ofMinutes(10))

            then("답을 받지 않고 자리가 풀린다") {
                branch.answer(branch.substitute, questionId).shouldRefuse(409, "SEAT_LOST")
                val question = branch.question(branch.asker, questionId)
                question.read<String>("$.status") shouldBe "WAITING"
                question.read<String?>("$.answerText") shouldBe null
            }

            then("자리를 놓친 사람도 다른 구성원과 똑같이 보인다") {
                val other = branch.others.first()
                val missed = branch.question(branch.substitute, questionId)
                missed.read<Boolean>("$.viewer.canClaim") shouldBe true
                missed.without() shouldBe branch.question(other, questionId).without()
            }

            then("그 사이 들어온 사람도, 놓친 사람도 다시 설 수 있다") {
                val late = branch.join("늦은사람")
                branch.question(late, questionId).read<Boolean>("$.viewer.counted") shouldBe true
                branch.claim(late, questionId).status shouldBe 200
                branch.claim(branch.substitute, questionId).shouldRefuse(409, "SEAT_TAKEN")
                branch.answer(branch.substitute, questionId).shouldRefuse(409, "SEAT_LOST")
                clock.advance(Duration.ofMinutes(10))
                branch.claim(branch.substitute, questionId).status shouldBe 200
                branch.answer(branch.substitute, questionId).status shouldBe 200
            }
        }

        given("아무도 서지 않은 질문과 답 없이 닫힌 질문에는") {
            val branch = branchOf(4)
            val questionId = branch.asked()

            then("누가 답해도 자리가 없다고 답한다") {
                branch.members.forEach { branch.answer(it, questionId).shouldRefuse(409, "SEAT_LOST") }
                clock.advance(Duration.ofHours(24).minusMinutes(5))
                branch.claim(branch.substitute, questionId).status shouldBe 200
                clock.advance(Duration.ofMinutes(10))
                branch.status(questionId) shouldBe "CLOSED"
                branch.members.forEach { branch.answer(it, questionId).shouldRefuse(409, "SEAT_LOST") }
            }
        }
    }
}
