package com.example.daetaai.question.application

import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.BaseQuestionTest
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.infrastructure.JpaQuestionRepository
import io.kotest.matchers.collections.shouldHaveSize
import java.time.Duration
import java.util.UUID
import java.util.concurrent.CompletableFuture
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.transaction.support.TransactionTemplate

/** 다른 호출이 질문을 잠근 동안 기다린 호출은, 기다린 뒤의 시각과 값으로 정한다. */
class LockWaitTest : BaseQuestionTest() {
    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    @Autowired
    private lateinit var questionRepository: JpaQuestionRepository

    @Autowired
    private lateinit var branchMemberRepository: JpaBranchMemberRepository

    init {
        given("맞히기가 기다리는 동안 공개 시각이 되면") {
            val branch = branchOf(5)
            val questionId = branch.answered("TEN_MINUTES")
            clock.advance(Duration.ofMinutes(10).minusSeconds(1))

            then("받지 않는다") {
                whileLocked(questionId, { branch.guess(branch.others.first(), questionId, branch.substitute.id) })
                    .shouldRefuse(409, "STATUS_CHANGED")
            }
        }

        given("24시간 직전에 대타가 서는 것과 24시간이 되어 올린 새 질문이 겹치면") {
            val branch = branchOf(4)
            val questionId = branch.asked()
            clock.advance(Duration.ofHours(24).minusSeconds(1))

            then("앞 질문이 이어지므로 새 질문은 받지 않는다") {
                whileLocked(questionId, { branch.ask(branch.asker) }) { question ->
                    question.claim(branchMemberRepository.findById(UUID.fromString(branch.substitute.id)).get(), clock.instant())
                    clock.advance(Duration.ofSeconds(1))
                }.shouldRefuse(409, "OPEN_QUESTION_EXISTS")
                branch.branch(branch.asker).read<List<Any>>("$.questions") shouldHaveSize 1
            }
        }
    }

    /** 질문을 잠그고 [change]한 채로 [call]을 부른다. 기다리는 동안 시계를 1초 옮기고 풀어 준다. */
    private fun whileLocked(
        questionId: String,
        call: () -> MockHttpServletResponse,
        change: (QuestionEntity) -> Unit = {},
    ): MockHttpServletResponse {
        val id = UUID.fromString(questionId)
        val branchId = questionRepository.findById(id).get().branchId
        val waiting = transactionTemplate.execute {
            change(questionRepository.findForUpdateByIdAndBranchId(id, branchId)!!)
            CompletableFuture.supplyAsync(call).also {
                Thread.sleep(LOCK_WAIT_MILLIS)
                clock.advance(Duration.ofSeconds(1))
            }
        }!!
        return waiting.get()
    }

    private companion object {
        const val LOCK_WAIT_MILLIS = 300L
    }
}
