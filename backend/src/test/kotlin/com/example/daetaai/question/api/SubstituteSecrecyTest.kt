package com.example.daetaai.question.api

import com.example.daetaai.branch.read
import com.example.daetaai.branch.text
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.PlayBranch
import com.example.daetaai.question.PlayMember
import com.example.daetaai.question.refusal
import com.example.daetaai.question.without
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.time.Duration
import org.springframework.mock.web.MockHttpServletResponse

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
                val substituteView = branch.question(branch.substitute, questionId)
                val memberView = branch.question(other, questionId)
                substituteView.without("candidates") shouldBe memberView.without("candidates")
                submitted.without("candidates") shouldBe memberView.without("candidates")
                substituteView.read<List<String>>("$.candidates[*].memberId") shouldBe branch.others.map { it.id }
                memberView.read<List<String>>("$.candidates[*].memberId") shouldBe (branch.members - branch.asker - other).map { it.id }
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
                val substituteView = branch.question(branch.substitute, questionId)
                substituteView.read<String>("$.viewer.guessedMemberId") shouldBe other.id
                substituteView.without("candidates", "viewer") shouldBe branch.question(other, questionId).without("candidates", "viewer")
                listOf("asker", "canClaim", "writing", "canGuess", "counted", "canReveal").forEach { field ->
                    withClue(field) {
                        substituteView.read<Boolean>("$.viewer.$field") shouldBe branch.question(other, questionId).read<Boolean>("$.viewer.$field")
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

        // 한 판 안에서 견주면 모두에게 똑같이 새는 값을 못 본다. 대타만 다른 두 판을 같은 시각에 두고 견준다.
        given("대타만 다른 두 지점에서") {
            val start = clock.instant()
            val games = listOf(1, 2).map { seat ->
                clock.advance(Duration.between(clock.instant(), start))
                val branch = branchOf(5)
                Game(branch, branch.members[seat], branch.asked())
            }
            val (one, two) = games

            then("쓰는 동안 나머지 사람의 응답이 같다") {
                games.forEach { it.branch.claim(it.substitute, it.questionId).status shouldBe 200 }
                listOf(0, 3, 4).forEach { withClue(it) { one.seenBy(it) shouldBe two.seenBy(it) } }
            }

            then("답이 나온 뒤에는 대타였던 사람까지 모두의 응답이 같다") {
                games.forEach { it.branch.answer(it.substitute, it.questionId).status shouldBe 200 }
                (0..4).forEach { withClue(it) { one.seenBy(it) shouldBe two.seenBy(it) } }
            }

            then("고른 뒤에도 같다") {
                games.forEach { game ->
                    listOf(1, 2, 3).forEach {
                        game.branch.guess(game.branch.members[it], game.questionId, game.branch.members[4].id).status shouldBe 200
                    }
                }
                (0..4).forEach { withClue(it) { one.seenBy(it) shouldBe two.seenBy(it) } }
            }
        }
    }

    private class Game(val branch: PlayBranch, val substitute: PlayMember, val questionId: String) {
        /** 구성원 하나가 보는 질문과 지점. 판마다 다른 id는 자리 이름으로 바꾼다. */
        fun seenBy(seat: Int): List<String> {
            val viewer = branch.members[seat]
            return listOf(branch.question(viewer, questionId), branch.branch(viewer)).map(::withoutIds)
        }

        private fun withoutIds(response: MockHttpServletResponse): String {
            response.status shouldBe 200
            val names = branch.members.mapIndexed { seat, member -> member.id to "구성원 $seat" } +
                listOf(questionId to "질문", branch.inviteCode to "초대 코드")
            return names.fold(response.text()) { text, (id, name) -> text.replace(id, name) }
        }
    }
}
