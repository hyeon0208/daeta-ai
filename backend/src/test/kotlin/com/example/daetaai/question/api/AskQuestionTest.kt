package com.example.daetaai.question.api

import com.example.daetaai.branch.atOnce
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.BaseQuestionTest
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.time.Duration

class AskQuestionTest : BaseQuestionTest() {
    init {
        given("세 명인 지점에서") {
            val branch = branchOf(3)

            then("질문할 수 없고, 네 번째 사람이 오면 할 수 있다") {
                branch.ask(branch.asker).shouldRefuse(409, "NOT_ENOUGH_MEMBERS")
                branch.join("구성원4")
                branch.ask(branch.asker).status shouldBe 201
            }
        }

        given("네 명인 지점에서") {
            val branch = branchOf(4)
            val questionId = branch.asked()

            then("질문은 대타를 기다리고, 공개 시간을 안 보내면 24시간이다") {
                val question = branch.question(branch.asker, questionId)
                question.status shouldBe 200
                question.read<String>("$.questionId") shouldBe questionId
                question.read<String>("$.status") shouldBe "WAITING"
                question.read<String>("$.text") shouldBe "주말에 뭐 하면 좋을까?"
                question.read<String>("$.department") shouldBe "MOM_NAGGING"
                question.read<String>("$.revealDelay") shouldBe "ONE_DAY"
                question.read<String>("$.askerNickname") shouldBe "구성원1"
                question.read<Boolean>("$.viewer.asker") shouldBe true
                question.read<Boolean>("$.viewer.canClaim") shouldBe false
                branch.question(branch.substitute, questionId).read<Boolean>("$.viewer.canClaim") shouldBe true
            }

            then("지점의 질문 목록에 보인다") {
                val branchView = branch.branch(branch.substitute)
                branchView.read<List<String>>("$.questions[*].questionId") shouldBe listOf(questionId)
                branchView.read<String>("$.questions[0].status") shouldBe "WAITING"
                branchView.read<String>("$.questions[0].askerNickname") shouldBe "구성원1"
            }

            then("끝나지 않은 질문이 있는 사람만 더 올릴 수 없다") {
                branch.ask(branch.asker).shouldRefuse(409, "OPEN_QUESTION_EXISTS")
                branch.branch(branch.asker).read<Boolean>("$.canAsk") shouldBe false
                branch.branch(branch.substitute).read<Boolean>("$.canAsk") shouldBe true
                branch.ask(branch.substitute, department = "MEME", revealDelay = "TEN_MINUTES").status shouldBe 201
            }

            then("정체가 공개되면 다시 올릴 수 있다") {
                branch.claim(branch.substitute, questionId).status shouldBe 200
                branch.answer(branch.substitute, questionId).status shouldBe 200
                branch.ask(branch.asker).shouldRefuse(409, "OPEN_QUESTION_EXISTS")
                branch.reveal(branch.asker, questionId).status shouldBe 200
                branch.branch(branch.asker).read<Boolean>("$.canAsk") shouldBe true
                branch.ask(branch.asker).status shouldBe 201
            }
        }

        given("답이 없는 질문은") {
            val branch = branchOf(4)

            then("24시간이 되면 닫히고 다시 올릴 수 있다") {
                val questionId = branch.asked()
                clock.advance(Duration.ofHours(24).minusSeconds(1))
                branch.status(questionId) shouldBe "WAITING"
                branch.ask(branch.asker).shouldRefuse(409, "OPEN_QUESTION_EXISTS")
                clock.advance(Duration.ofSeconds(1))
                branch.status(questionId) shouldBe "CLOSED"
                branch.branch(branch.asker).read<Boolean>("$.canAsk") shouldBe true
                branch.ask(branch.asker).status shouldBe 201
            }
        }

        given("24시간이 될 때 대타가 쓰는 중이면") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            clock.advance(Duration.ofHours(24).minusMinutes(5))
            branch.claim(branch.substitute, questionId).status shouldBe 200

            then("대타의 10분이 끝난 뒤에 닫힌다") {
                clock.advance(Duration.ofMinutes(10).minusSeconds(1))
                branch.status(questionId) shouldBe "ANSWERING"
                clock.advance(Duration.ofSeconds(1))
                branch.status(questionId) shouldBe "CLOSED"
            }
        }

        given("질문이 51개인 지점의") {
            val branch = branchOf(4)
            val questionIds = List(51) { branch.asked().also { clock.advance(Duration.ofHours(24)) } }

            then("목록에는 최근 것부터 50개가 보인다") {
                branch.branch(branch.asker).read<List<String>>("$.questions[*].questionId") shouldBe questionIds.reversed().take(50)
            }
        }

        given("받을 수 없는 질문을 보내면") {
            val branch = branchOf(4)

            then("개인정보 모양은 글자 수를 넘겨도 개인정보로 거절한다") {
                listOf("010-1234-5678로 전화해", "minji@mail.com 이 뭐야?", "990101-2345678", "가".repeat(300) + " 01012345678").forEach {
                    withClue(it) { branch.ask(branch.asker, text = it).shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED") }
                }
            }

            then("빈 글, 긴 글, 저장할 수 없는 글자, 없는 부서와 공개 시간은 거절한다") {
                listOf(null, "", "  \n ", "\u3164\u200B", "가".repeat(301), "끝\u0000", "뒤\u202E집기", "\uD800").forEach {
                    withClue(it) { branch.ask(branch.asker, text = it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                listOf(null, "", "TEACHER", 0).forEach {
                    withClue(it) { branch.ask(branch.asker, department = it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                branch.ask(branch.asker, revealDelay = "TWO_DAYS").shouldRefuse(400, "INVALID_REQUEST")
            }

            then("거절된 질문은 남지 않는다") {
                branch.branch(branch.asker).read<List<Any>>("$.questions") shouldHaveSize 0
            }
        }

        given("줄바꿈과 이모지가 든 300자 질문은") {
            val branch = branchOf(4)
            val text = "첫 줄\n둘째 줄\t👨\u200D👩\u200D👧 ❤\uFE0F ".padEnd(300, '가')

            then("보낸 그대로 남는다") {
                val response = branch.ask(branch.asker, text = text)
                response.status shouldBe 201
                branch.question(branch.asker, response.read("$.questionId")).read<String>("$.text") shouldBe text
            }
        }

        given("앞뒤에 공백이 있는 질문과 답은") {
            val branch = branchOf(4)

            then("공백을 빼고 남는다") {
                val questionId = branch.ask(branch.asker, text = " \n주말에\n뭐 해? \n").read<String>("$.questionId")
                branch.claim(branch.substitute, questionId).status shouldBe 200
                branch.answer(branch.substitute, questionId, "\n 이불부터\n개. ").status shouldBe 200
                val question = branch.question(branch.asker, questionId)
                question.read<String>("$.text") shouldBe "주말에\n뭐 해?"
                question.read<String>("$.answerText") shouldBe "이불부터\n개."
            }
        }

        given("한 사람이 동시에 다섯 번 올리면") {
            // 한 번으로는 우연히 차례대로 끝날 수 있어 여러 지점에서 되풀이한다.
            val rounds = List(10) {
                val branch = branchOf(4)
                branch to atOnce(5) { branch.ask(branch.asker) }
            }

            then("하나만 된다") {
                rounds.forEach { (branch, answers) ->
                    answers.count { it.status == 201 } shouldBe 1
                    answers.filter { it.status != 201 }.forEach { it.shouldRefuse(409, "OPEN_QUESTION_EXISTS") }
                    branch.branch(branch.asker).read<List<Any>>("$.questions") shouldHaveSize 1
                }
            }
        }
    }
}
