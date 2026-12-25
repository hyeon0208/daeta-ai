package com.example.daetaai.question.application

import com.example.daetaai.branch.application.BranchMemberReadService
import com.example.daetaai.branch.domain.BranchEntity
import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.branch.infrastructure.JpaBranchRepository
import com.example.daetaai.question.application.dto.AskQuestionRequest
import com.example.daetaai.question.application.dto.AskQuestionResponse
import com.example.daetaai.question.application.dto.GuessRequest
import com.example.daetaai.question.application.dto.QuestionResponse
import com.example.daetaai.question.application.dto.SubmitAnswerRequest
import com.example.daetaai.question.domain.GuessEntity
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.domain.QuestionStatus
import com.example.daetaai.question.domain.RevealDelay
import com.example.daetaai.question.infrastructure.JpaGuessRepository
import com.example.daetaai.question.infrastructure.JpaQuestionRepository
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import java.time.Clock
import java.time.Instant
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 질문 한 줄(질문하기는 내 앞 질문과 지점)을 잠근 뒤에 시각을 읽고 단계를 정한다. 잠금을 기다리는 동안 지난 시각도 지난 것으로 본다.
 * 거절은 단계를 먼저 본다. 답이 나온 뒤에는 거절 코드로도 대타가 드러나지 않아야 한다.
 */
@Service
@Transactional
class QuestionWriteService(
    private val branchRepository: JpaBranchRepository,
    private val branchMemberRepository: JpaBranchMemberRepository,
    private val questionRepository: JpaQuestionRepository,
    private val guessRepository: JpaGuessRepository,
    private val branchMemberReadService: BranchMemberReadService,
    private val questionReadService: QuestionReadService,
    private val clock: Clock,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun askQuestion(inviteCode: String, authorization: String?, request: AskQuestionRequest): AskQuestionResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)
        // 24시간이 되는 순간 앞 질문에 대타가 서는 중이면, 섰는지 정해질 때까지 기다린다.
        questionRepository.findFirstForUpdateByBranchIdAndAskerIdOrderByAskedAtDesc(me.branchId, me.id)
        val branch = branchRepository.findForUpdateByInviteCode(inviteCode) ?: throw BusinessException(ErrorCode.BRANCH_NOT_FOUND)
        val now = Instant.now(clock)
        if (branchMemberRepository.countByBranchId(branch.id) < BranchEntity.MIN_MEMBERS_TO_ASK) {
            throw BusinessException(ErrorCode.NOT_ENOUGH_MEMBERS)
        }
        if (questionReadService.hasOpenQuestion(me, now)) {
            throw BusinessException(ErrorCode.OPEN_QUESTION_EXISTS)
        }

        val question = questionRepository.save(
            QuestionEntity(
                branchId = branch.id,
                askerId = me.id,
                text = request.text,
                department = request.department,
                revealDelay = request.revealDelay ?: RevealDelay.ONE_DAY,
                askedAt = now,
            ),
        )
        branch.recordActivity(now)
        logger.info("event=question_asked question={}", question.id)

        return AskQuestionResponse.from(question)
    }

    fun claimSubstitute(inviteCode: String, authorization: String?, questionId: UUID): QuestionResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)
        val question = lockQuestion(me, questionId)
        val now = Instant.now(clock)
        val status = question.statusAt(now)
        if (status != QuestionStatus.WAITING && status != QuestionStatus.ANSWERING) {
            throw BusinessException(ErrorCode.STATUS_CHANGED)
        }
        if (me.id == question.askerId) {
            throw BusinessException(ErrorCode.ASKER_CANNOT_SUBSTITUTE)
        }
        if (status == QuestionStatus.WAITING) {
            question.claim(me, now)
        } else if (!question.isWriting(me, now)) {
            throw BusinessException(ErrorCode.SEAT_TAKEN)
        }

        return questionReadService.getQuestionSeenBy(me, question, now)
    }

    fun submitAnswer(inviteCode: String, authorization: String?, questionId: UUID, request: SubmitAnswerRequest): QuestionResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)
        val question = lockQuestion(me, questionId)
        val now = Instant.now(clock)
        if (question.answeredAt != null) {
            throw BusinessException(ErrorCode.STATUS_CHANGED)
        }
        if (!question.isWriting(me, now)) {
            throw BusinessException(ErrorCode.SEAT_LOST)
        }

        question.answer(request.text, now)
        recordActivity(question, now)
        logger.info("event=question_answered question={}", question.id)

        return questionReadService.getQuestionSeenBy(me, question, now)
    }

    fun submitGuess(inviteCode: String, authorization: String?, questionId: UUID, request: GuessRequest): QuestionResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)
        val question = lockQuestion(me, questionId)
        val now = Instant.now(clock)
        if (question.statusAt(now) != QuestionStatus.GUESSING) {
            throw BusinessException(ErrorCode.STATUS_CHANGED)
        }
        val guessers = guessRepository.findAllByQuestionId(question.id).map { it.guesserId }
        if (me.id in guessers) {
            throw BusinessException(ErrorCode.ALREADY_GUESSED)
        }
        val members = branchMemberRepository.findAllByBranchIdOrderByJoinedAt(me.branchId)
        if (question.candidatesFor(me, members, now).none { it.id == request.memberId }) {
            throw BusinessException(ErrorCode.INVALID_REQUEST)
        }

        guessRepository.save(GuessEntity(questionId = question.id, guesserId = me.id, pickedId = request.memberId))
        recordActivity(question, now)
        if (members.filter { question.countsGuessOf(it, now) }.all { it.id == me.id || it.id in guessers }) {
            reveal(question, now)
        }

        return questionReadService.getQuestionSeenBy(me, question, now)
    }

    fun revealSubstitute(inviteCode: String, authorization: String?, questionId: UUID): QuestionResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)
        val question = lockQuestion(me, questionId)
        val now = Instant.now(clock)
        if (me.id != question.askerId) {
            throw BusinessException(ErrorCode.ASKER_ONLY)
        }
        when (question.statusAt(now)) {
            QuestionStatus.GUESSING -> reveal(question, now)
            QuestionStatus.REVEALED -> Unit
            else -> throw BusinessException(ErrorCode.STATUS_CHANGED)
        }

        return questionReadService.getQuestionSeenBy(me, question, now)
    }

    private fun lockQuestion(me: BranchMemberEntity, questionId: UUID): QuestionEntity =
        questionRepository.findForUpdateByIdAndBranchId(questionId, me.branchId)
            ?: throw BusinessException(ErrorCode.QUESTION_NOT_FOUND)

    private fun reveal(question: QuestionEntity, now: Instant) {
        question.reveal(now)
        logger.info("event=question_revealed question={}", question.id)
    }

    private fun recordActivity(question: QuestionEntity, now: Instant) {
        branchRepository.getReferenceById(question.branchId).recordActivity(now)
    }
}
