package com.example.daetaai.question.application

import com.example.daetaai.branch.read
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.PlayBranch
import io.kotest.matchers.shouldBe
import java.time.Duration

class BranchScoreTest : BaseQuestionTest() {
    private fun scores(branch: PlayBranch): List<Int> =
        branch.branch(branch.asker).read("$.members[*].score")

    init {
        given("네 명 가운데 한 명이 맞히고 두 명이 틀리고, 대타와 늦게 들어온 사람도 고른 판에서") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            val late = branch.join("늦은사람")
            branch.answer(branch.substitute, questionId).status shouldBe 200
            val one = branch.others[0]
            val two = branch.others[1]
            branch.guess(branch.substitute, questionId, one.id).status shouldBe 200
            branch.guess(late, questionId, branch.substitute.id).status shouldBe 200
            branch.guess(branch.asker, questionId, one.id).status shouldBe 200
            branch.guess(one, questionId, branch.substitute.id).status shouldBe 200
            val before = scores(branch)
            branch.guess(two, questionId, one.id).status shouldBe 200

            then("공개 전 점수는 그대로였다") {
                before shouldBe listOf(0, 0, 0, 0, 0)
            }

            then("대타의 닉네임과 맞힌 사람, 속은 사람 수가 보인다") {
                branch.members.forEach {
                    val reveal = branch.question(it, questionId)
                    reveal.read<String>("$.reveal.substituteMemberId") shouldBe branch.substitute.id
                    reveal.read<String>("$.reveal.substituteNickname") shouldBe branch.substitute.nickname
                    reveal.read<List<String>>("$.reveal.correctNicknames") shouldBe listOf(one.nickname)
                    reveal.read<Int>("$.reveal.fooledCount") shouldBe 2
                }
            }

            then("내가 맞혔는지는 나에게만 맞게 보이고, 대타에게는 없다") {
                val myGuess = branch.members.map { branch.question(it, questionId).read<Boolean?>("$.reveal.myGuessCorrect") }
                myGuess shouldBe listOf(false, null, true, false, true)
            }

            then("맞힌 사람은 1점, 대타는 2점이고 여러 번 읽어도 같다") {
                repeat(3) { scores(branch) shouldBe listOf(0, 2, 1, 0, 0) }
            }

            then("그 뒤 질문이 50개를 넘어도 점수는 남고, 다음 판의 점수가 더해진다") {
                repeat(50) {
                    branch.asked()
                    clock.advance(Duration.ofHours(24))
                }
                branch.branch(branch.asker).read<List<String>>("$.questions[*].status").toSet() shouldBe setOf("CLOSED")
                scores(branch) shouldBe listOf(0, 2, 1, 0, 0)

                val next = branch.answered()
                branch.guess(one, next, branch.substitute.id).status shouldBe 200
                branch.guess(late, next, one.id).status shouldBe 200
                scores(branch) shouldBe listOf(0, 2, 1, 0, 0)
                branch.reveal(branch.asker, next).status shouldBe 200
                scores(branch) shouldBe listOf(0, 3, 2, 0, 0)
            }
        }

        given("고르지 않은 사람이 있는 판이 공개되면") {
            val branch = branchOf(4)
            val questionId = branch.answered("TEN_MINUTES")
            branch.guess(branch.asker, questionId, branch.others.first().id).status shouldBe 200
            clock.advance(Duration.ofMinutes(10))

            then("고르지 않은 사람은 속은 사람으로 세지 않는다") {
                val seen = branch.question(branch.others.first(), questionId)
                seen.read<Int>("$.reveal.fooledCount") shouldBe 1
                seen.read<List<String>>("$.reveal.correctNicknames") shouldBe emptyList()
                seen.read<Boolean?>("$.reveal.myGuessCorrect") shouldBe null
                scores(branch) shouldBe listOf(0, 1, 0, 0)
            }
        }
    }
}
