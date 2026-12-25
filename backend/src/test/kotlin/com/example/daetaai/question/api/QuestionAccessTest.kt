package com.example.daetaai.question.api

import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.PlayBranch
import com.example.daetaai.question.PlayMember
import com.example.daetaai.question.without
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import java.util.UUID
import org.springframework.mock.web.MockHttpServletResponse

class QuestionAccessTest : BaseQuestionTest() {
    init {
        given("지점 두 곳에 질문이 하나씩 있을 때") {
            val mine = branchOf(4)
            val other = branchOf(4)

            val guessing = branchOf(4)
            listOf(
                Triple("대타를 기다리는", mine, mine.asked()),
                Triple("맞히는 중인", guessing, guessing.answered()),
            ).forEach { (stage, branch, questionId) ->
                then("$stage 질문은 이 지점의 표가 없으면 보거나 움직일 수 없다") {
                    val before = branch.members.map { branch.question(it, questionId).without() to branch.branch(it).without() }
                    listOf(null, other.substitute, PlayMember("", "", "틀린표")).forEach { stranger ->
                        questionCalls(branch, questionId, stranger).forEach { (name, call) ->
                            withClue("$name ${stranger?.token}") { call().shouldRefuse(401, "MEMBER_REQUIRED") }
                        }
                        branch.ask(stranger).shouldRefuse(401, "MEMBER_REQUIRED")
                    }
                    branch.members.map { branch.question(it, questionId).without() to branch.branch(it).without() } shouldBe before
                }
            }

            then("내 지점 주소로 다른 지점의 질문이나 없는 질문을 부르면 없다고 답한다") {
                listOf(other.answered(), UUID.randomUUID().toString()).forEach { questionId ->
                    questionCalls(mine, questionId, mine.asker).forEach { (name, call) ->
                        withClue(name) { call().shouldRefuse(404, "QUESTION_NOT_FOUND") }
                    }
                }
            }

            then("질문 id가 UUID 모양이 아니면 잘못된 요청이다") {
                questionCalls(mine, "nowhere", mine.asker).forEach { (name, call) ->
                    withClue(name) { call().shouldRefuse(400, "INVALID_REQUEST") }
                }
            }
        }
    }

    private fun questionCalls(branch: PlayBranch, questionId: String, member: PlayMember?): Map<String, () -> MockHttpServletResponse> =
        mapOf(
            "getQuestion" to { branch.question(member, questionId) },
            "claimSubstitute" to { branch.claim(member, questionId) },
            "submitAnswer" to { branch.answer(member, questionId) },
            "submitGuess" to { branch.guess(member, questionId, branch.substitute.id) },
            "revealSubstitute" to { branch.reveal(member, questionId) },
        )
}
