package com.example.daetaai.question.application

import com.example.daetaai.branch.infrastructure.JpaBranchRepository
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.PlayBranch
import io.kotest.matchers.shouldBe
import java.time.Duration
import java.time.Instant
import org.springframework.beans.factory.annotation.Autowired

/** 마지막 활동은 30일 뒤 삭제가 쓴다. 빠지면 놀고 있는 지점의 글이 지워진다. */
class BranchActivityTest : BaseQuestionTest() {
    @Autowired
    private lateinit var branchRepository: JpaBranchRepository

    init {
        given("한 판을 하는 동안") {
            val branch = branchOf(4)

            then("들어오기, 질문, 답, 맞히기만 마지막 활동을 바꾼다") {
                branch.lastActivityAt() shouldBe clock.instant()

                val questionId = afterOneMinute { branch.asked() }
                branch.lastActivityAt() shouldBe clock.instant()
                val askedAt = clock.instant()

                afterOneMinute { branch.claim(branch.substitute, questionId) }.status shouldBe 200
                branch.lastActivityAt() shouldBe askedAt

                afterOneMinute { branch.answer(branch.substitute, questionId) }.status shouldBe 200
                branch.lastActivityAt() shouldBe clock.instant()

                afterOneMinute { branch.guess(branch.others.first(), questionId, branch.substitute.id) }.status shouldBe 200
                branch.lastActivityAt() shouldBe clock.instant()
                val guessedAt = clock.instant()

                afterOneMinute { branch.reveal(branch.asker, questionId) }.status shouldBe 200
                branch.lastActivityAt() shouldBe guessedAt
            }
        }
    }

    private fun <T> afterOneMinute(call: () -> T): T {
        clock.advance(Duration.ofMinutes(1))
        return call()
    }

    private fun PlayBranch.lastActivityAt(): Instant =
        branchRepository.findAll().single { it.inviteCode == inviteCode }.lastActivityAt
}
