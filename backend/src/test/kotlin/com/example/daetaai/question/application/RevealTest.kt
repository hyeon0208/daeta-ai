package com.example.daetaai.question.application

import com.example.daetaai.branch.atOnce
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.without
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import java.time.Duration
import java.time.Instant

class RevealTest : BaseQuestionTest() {
    init {
        given("대타가 설 때 있던 구성원이") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            val late = branch.join("늦은사람")
            branch.answer(branch.substitute, questionId).status shouldBe 200
            val (one, two) = branch.others

            then("대타를 빼고 모두 고르면 늦게 온 사람을 기다리지 않고 공개된다") {
                branch.guess(branch.substitute, questionId, one.id).read<String>("$.status") shouldBe "GUESSING"
                branch.guess(branch.asker, questionId, one.id).read<String>("$.status") shouldBe "GUESSING"
                branch.guess(one, questionId, two.id).read<String>("$.status") shouldBe "GUESSING"
                val last = branch.guess(two, questionId, branch.substitute.id)
                last.read<String>("$.status") shouldBe "REVEALED"
                last.read<String>("$.reveal.substituteMemberId") shouldBe branch.substitute.id
                Instant.parse(last.read("$.reveal.revealedAt")) shouldBe clock.instant()
                branch.guess(late, questionId, one.id).shouldRefuse(409, "STATUS_CHANGED")
            }
        }

        given("고르지 않은 마지막 두 명이 동시에 고르면") {
            val rounds = List(5) {
                val branch = branchOf(4)
                val questionId = branch.answered()
                branch.guess(branch.asker, questionId, branch.substitute.id).status shouldBe 200
                val answers = atOnce(2) { branch.guess(branch.others[it - 1], questionId, branch.substitute.id) }
                Triple(branch, questionId, answers)
            }

            then("둘 다 받고 공개된다") {
                rounds.forEach { (branch, questionId, answers) ->
                    answers.map { it.status } shouldBe listOf(200, 200)
                    branch.question(branch.asker, questionId).read<List<String>>("$.reveal.correctNicknames").size shouldBe 3
                }
            }
        }

        given("마지막 맞히기와 질문한 사람의 공개가 겹치면") {
            val rounds = List(5) {
                val branch = branchOf(4)
                val questionId = branch.answered()
                val (one, last) = branch.others
                branch.guess(branch.asker, questionId, one.id).status shouldBe 200
                branch.guess(one, questionId, branch.substitute.id).status shouldBe 200
                val answers = atOnce(2) { if (it == 1) branch.guess(last, questionId, one.id) else branch.reveal(branch.asker, questionId) }
                Triple(branch, questionId, answers)
            }

            then("한 번 공개되고, 받아들인 맞히기만 센다") {
                rounds.forEach { (branch, questionId, answers) ->
                    val (guess, reveal) = answers
                    reveal.status shouldBe 200
                    guess.status shouldBeIn listOf(200, 409)
                    val fooled = if (guess.status == 200) 2 else 1
                    branch.question(branch.asker, questionId).read<Int>("$.reveal.fooledCount") shouldBe fooled
                    branch.branch(branch.asker).read<List<Int>>("$.members[*].score") shouldBe listOf(0, fooled, 1, 0)
                }
            }
        }

        given("질문한 사람이") {
            val branch = branchOf(4)
            val questionId = branch.asked()

            then("답이 나오기 전에는 공개할 수 없고, 다른 사람은 언제나 공개할 수 없다") {
                val refused = {
                    branch.reveal(branch.asker, questionId).shouldRefuse(409, "STATUS_CHANGED")
                    (branch.members - branch.asker).forEach { branch.reveal(it, questionId).shouldRefuse(403, "ASKER_ONLY") }
                }
                refused()
                branch.claim(branch.substitute, questionId).status shouldBe 200
                refused()
                clock.advance(Duration.ofHours(24))
                branch.status(questionId) shouldBe "CLOSED"
                refused()
            }

            then("먼저 공개하면 바로 공개되고, 나중에 다시 불러도 같다") {
                val played = branch.answered()
                (branch.members - branch.asker).forEach { branch.reveal(it, played).shouldRefuse(403, "ASKER_ONLY") }
                branch.question(branch.asker, played).read<Boolean>("$.viewer.canReveal") shouldBe true
                branch.question(branch.substitute, played).read<Boolean>("$.viewer.canReveal") shouldBe false
                clock.advance(Duration.ofMinutes(3))
                val revealedAt = clock.instant()
                val revealed = branch.reveal(branch.asker, played)
                revealed.read<String>("$.status") shouldBe "REVEALED"
                Instant.parse(revealed.read("$.reveal.revealedAt")) shouldBe revealedAt
                listOf(Duration.ofMinutes(1), Duration.ofDays(2)).forEach {
                    clock.advance(it)
                    branch.reveal(branch.asker, played).without() shouldBe revealed.without()
                    branch.question(branch.asker, played).without() shouldBe revealed.without()
                }
                (branch.members - branch.asker).forEach { branch.reveal(it, played).shouldRefuse(403, "ASKER_ONLY") }
            }
        }

        given("공개 시간을 고르면") {
            mapOf(
                "TEN_MINUTES" to Duration.ofMinutes(10),
                "ONE_HOUR" to Duration.ofHours(1),
                "ONE_DAY" to Duration.ofHours(24),
            ).forEach { (revealDelay, delay) ->
                then("$revealDelay 뒤 그 시각에 저절로 공개된다") {
                    val branch = branchOf(4)
                    val questionId = branch.answered(revealDelay)
                    val dueAt = clock.instant() + delay
                    withClue(revealDelay) {
                        clock.advance(delay.minusSeconds(1))
                        val before = branch.question(branch.asker, questionId)
                        before.read<String>("$.status") shouldBe "GUESSING"
                        Instant.parse(before.read("$.revealDueAt")) shouldBe dueAt
                        branch.guess(branch.asker, questionId, branch.substitute.id).status shouldBe 200

                        clock.advance(Duration.ofSeconds(1))
                        val after = branch.question(branch.asker, questionId)
                        after.read<String>("$.status") shouldBe "REVEALED"
                        after.read<String?>("$.revealDueAt") shouldBe null
                        after.read<List<Any>>("$.candidates") shouldBe emptyList()
                        Instant.parse(after.read("$.reveal.revealedAt")) shouldBe dueAt
                        branch.guess(branch.others.first(), questionId, branch.substitute.id).shouldRefuse(409, "STATUS_CHANGED")

                        clock.advance(Duration.ofMinutes(1))
                        branch.reveal(branch.asker, questionId).without() shouldBe after.without()
                    }
                }
            }
        }
    }
}
