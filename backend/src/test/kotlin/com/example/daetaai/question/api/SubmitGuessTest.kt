package com.example.daetaai.question.api

import com.example.daetaai.branch.atOnce
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.BaseQuestionTest
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import java.time.Duration

class SubmitGuessTest : BaseQuestionTest() {
    init {
        given("맞히는 중인 질문에서") {
            val branch = branchOf(5)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            val late = branch.join("늦은사람")
            branch.answer(branch.substitute, questionId).status shouldBe 200
            val stranger = branchOf(1).asker
            val (one, two) = branch.others

            then("후보가 아닌 사람을 고르면 거절하고 다시 고를 수 있다") {
                listOf(one.id, branch.asker.id, late.id, stranger.id, "nobody", "", null).forEach {
                    withClue(it) { branch.guess(one, questionId, it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                branch.question(one, questionId).read<Boolean>("$.viewer.canGuess") shouldBe true
            }

            then("한 번 고르면 남고, 다시 고를 수 없다") {
                val guessed = branch.guess(one, questionId, two.id)
                guessed.status shouldBe 200
                listOf(guessed, branch.question(one, questionId)).forEach {
                    it.read<String>("$.viewer.guessedMemberId") shouldBe two.id
                    it.read<Boolean>("$.viewer.canGuess") shouldBe false
                    it.read<String>("$.status") shouldBe "GUESSING"
                }
                listOf(branch.substitute.id, two.id, one.id).forEach {
                    branch.guess(one, questionId, it).shouldRefuse(409, "ALREADY_GUESSED")
                }
                branch.question(one, questionId).read<String>("$.viewer.guessedMemberId") shouldBe two.id
            }

            then("대타의 고르는 척도 한 번이다") {
                branch.guess(branch.substitute, questionId, branch.substitute.id).shouldRefuse(400, "INVALID_REQUEST")
                branch.guess(branch.substitute, questionId, two.id).read<String>("$.viewer.guessedMemberId") shouldBe two.id
                branch.guess(branch.substitute, questionId, one.id).shouldRefuse(409, "ALREADY_GUESSED")
            }

            then("대타가 선 뒤 들어온 사람도 고르지만 점수에는 들지 않는다고 보인다") {
                val seen = branch.question(late, questionId)
                seen.read<Boolean>("$.viewer.counted") shouldBe false
                seen.read<Boolean>("$.viewer.canGuess") shouldBe true
                seen.read<List<String>>("$.candidates[*].memberId") shouldBe (listOf(branch.substitute) + branch.others - late).map { it.id }
                branch.guess(late, questionId, one.id).status shouldBe 200
                branch.guess(late, questionId, one.id).shouldRefuse(409, "ALREADY_GUESSED")
                branch.question(one, questionId).read<Boolean>("$.viewer.counted") shouldBe true
            }
        }

        given("답이 나오기 전과 답 없이 닫힌 뒤에는") {
            val branch = branchOf(4)
            val questionId = branch.asked()

            then("고를 수 없다") {
                val refused = { branch.members.forEach { branch.guess(it, questionId, branch.substitute.id).shouldRefuse(409, "STATUS_CHANGED") } }
                refused()
                branch.claim(branch.substitute, questionId).status shouldBe 200
                refused()
                clock.advance(Duration.ofHours(24))
                branch.status(questionId) shouldBe "CLOSED"
                refused()
            }
        }

        given("한 사람이 동시에 다섯 번 고르면") {
            val branch = branchOf(5)
            val questionId = branch.answered()
            val answers = atOnce(5) { branch.guess(branch.asker, questionId, branch.others.first().id) }

            then("하나만 된다") {
                answers.count { it.status == 200 } shouldBe 1
                answers.filter { it.status != 200 }.forEach { it.shouldRefuse(409, "ALREADY_GUESSED") }
            }
        }
    }
}
