package com.example.daetaai.question.api

import com.example.daetaai.branch.read
import com.example.daetaai.branch.text
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.refusal
import com.example.daetaai.question.without
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

class SubstituteSecrecyTest : BaseQuestionTest() {
    init {
        given("대타가 답을 쓰는 동안") {
            val branch = branchOf(5)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200

            then("다른 사람의 응답에는 대타를 가리키는 값이 없다") {
                (branch.members - branch.substitute).forEach {
                    val seen = branch.question(it, questionId).text()
                    withClue(it.nickname) {
                        seen shouldNotContain branch.substitute.id
                        seen shouldNotContain branch.substitute.nickname
                    }
                }
                val (one, two) = branch.others
                branch.question(one, questionId).without() shouldBe branch.question(two, questionId).without()
            }

            then("지점 화면은 대타에게도 다른 사람에게도 같다") {
                branch.others.forEach {
                    branch.branch(it).without("myMemberId") shouldBe branch.branch(branch.substitute).without("myMemberId")
                }
            }
        }

        given("답이 나온 뒤 정체 공개 전까지") {
            val branch = branchOf(5)
            val questionId = branch.asked()
            branch.claim(branch.substitute, questionId).status shouldBe 200
            val submitted = branch.answer(branch.substitute, questionId)
            val other = branch.others.first()

            then("정체도, 누가 썼는지도 싣지 않는다") {
                branch.members.forEach {
                    withClue(it.nickname) {
                        val seen = branch.question(it, questionId)
                        seen.read<Any?>("$.reveal") shouldBe null
                        seen.read<Boolean>("$.viewer.writing") shouldBe false
                        seen.read<String?>("$.answerDueAt") shouldBe null
                        seen.read<List<Int>>("$.candidates[*].memberId").size shouldBe if (it == branch.asker) 4 else 3
                    }
                }
            }

            then("대타의 응답은 후보에서 자기가 빠지는 것만 다르다") {
                val his = branch.question(branch.substitute, questionId)
                val hers = branch.question(other, questionId)
                his.without("candidates") shouldBe hers.without("candidates")
                submitted.without("candidates") shouldBe hers.without("candidates")
                his.read<List<String>>("$.candidates[*].memberId") shouldBe branch.others.map { it.id }
                hers.read<List<String>>("$.candidates[*].memberId") shouldBe (branch.members - branch.asker - other).map { it.id }
                branch.branch(branch.substitute).without("myMemberId") shouldBe branch.branch(other).without("myMemberId")
            }

            then("대타가 고르는 척해도 다른 사람의 응답은 바뀌지 않는다") {
                val watchers = branch.members - branch.substitute
                val seen = { watchers.map { branch.question(it, questionId).without() to branch.branch(it).without() } }
                val before = seen()
                branch.guess(branch.substitute, questionId, other.id).status shouldBe 200
                seen() shouldBe before
            }

            then("고른 다음의 응답과 거절도 대타와 나머지가 같다") {
                val picked = branch.others.last().id
                branch.guess(other, questionId, picked).status shouldBe 200
                val his = branch.question(branch.substitute, questionId)
                his.read<String>("$.viewer.guessedMemberId") shouldBe other.id
                his.without("candidates", "viewer") shouldBe branch.question(other, questionId).without("candidates", "viewer")
                listOf("asker", "canClaim", "writing", "canGuess", "counted", "canReveal").forEach { field ->
                    withClue(field) {
                        his.read<Boolean>("$.viewer.$field") shouldBe branch.question(other, questionId).read<Boolean>("$.viewer.$field")
                    }
                }
                listOf(
                    { branch.claim(branch.substitute, questionId) to branch.claim(other, questionId) },
                    { branch.answer(branch.substitute, questionId) to branch.answer(other, questionId) },
                    { branch.guess(branch.substitute, questionId, picked) to branch.guess(other, questionId, picked) },
                    { branch.reveal(branch.substitute, questionId) to branch.reveal(other, questionId) },
                ).forEach { call ->
                    val (substitute, member) = call()
                    substitute.refusal() shouldBe member.refusal()
                }
            }
        }
    }
}
