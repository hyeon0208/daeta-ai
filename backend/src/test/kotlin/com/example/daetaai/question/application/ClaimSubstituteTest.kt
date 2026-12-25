package com.example.daetaai.question.application

import com.example.daetaai.branch.atOnce
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.branch.text
import com.example.daetaai.question.BaseQuestionTest
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.time.Duration

class ClaimSubstituteTest : BaseQuestionTest() {
    init {
        given("질문이 대타를 기다릴 때") {
            val branch = branchOf(7)
            val questionId = branch.asked()

            then("질문한 사람은 설 수 없다") {
                branch.claim(branch.asker, questionId).shouldRefuse(403, "ASKER_CANNOT_SUBSTITUTE")
                branch.status(questionId) shouldBe "WAITING"
            }

            `when`("나머지 여섯 명이 동시에 누르면") {
                val candidates = branch.members.drop(1)
                val answers = atOnce(6) { branch.claim(candidates[it - 1], questionId) }
                val seated = candidates[answers.indexOfFirst { it.status == 200 }]

                then("한 명만 대타가 되고 나머지는 늦었다는 답을 받는다") {
                    answers.count { it.status == 200 } shouldBe 1
                    val mine = answers.single { it.status == 200 }
                    mine.read<String>("$.status") shouldBe "ANSWERING"
                    mine.read<Boolean>("$.viewer.writing") shouldBe true
                    answers.filter { it.status != 200 }.forEach { it.shouldRefuse(409, "SEAT_TAKEN") }
                }

                then("대타가 다시 불러도 그대로 성공한다") {
                    val again = branch.claim(seated, questionId)
                    again.status shouldBe 200
                    again.read<Boolean>("$.viewer.writing") shouldBe true
                }

                then("질문한 사람은 여전히 설 수 없다") {
                    branch.claim(branch.asker, questionId).shouldRefuse(403, "ASKER_CANNOT_SUBSTITUTE")
                }

                then("다른 사람에게는 정해졌다는 것만 보인다") {
                    (branch.members - seated).forEach {
                        val seen = branch.question(it, questionId)
                        withClue(it.nickname) {
                            seen.read<String>("$.status") shouldBe "ANSWERING"
                            seen.read<Boolean>("$.viewer.writing") shouldBe false
                            seen.read<Boolean>("$.viewer.canClaim") shouldBe false
                            seen.text() shouldNotContain seated.id
                            seen.text() shouldNotContain seated.nickname
                        }
                    }
                }
            }
        }

        given("답이 나온 질문은") {
            val branch = branchOf(4)
            val questionId = branch.answered()

            then("공개 전에도 뒤에도 누가 불러도 단계가 바뀌었다고 답한다") {
                branch.members.forEach { branch.claim(it, questionId).shouldRefuse(409, "STATUS_CHANGED") }
                branch.reveal(branch.asker, questionId).status shouldBe 200
                branch.members.forEach { branch.claim(it, questionId).shouldRefuse(409, "STATUS_CHANGED") }
            }
        }

        given("답 없이 닫힌 질문은") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            clock.advance(Duration.ofHours(24))

            then("아무도 설 수 없다") {
                branch.members.forEach { branch.claim(it, questionId).shouldRefuse(409, "STATUS_CHANGED") }
                branch.question(branch.substitute, questionId).read<Boolean>("$.viewer.canClaim") shouldBe false
            }
        }
    }
}
