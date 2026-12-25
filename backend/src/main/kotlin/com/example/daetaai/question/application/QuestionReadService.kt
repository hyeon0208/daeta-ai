package com.example.daetaai.question.application

import com.example.daetaai.branch.application.BranchMemberReadService
import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.question.application.dto.QuestionResponse
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.domain.QuestionStatus
import com.example.daetaai.question.infrastructure.JpaGuessRepository
import com.example.daetaai.question.infrastructure.JpaQuestionRepository
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import java.time.Clock
import java.time.Instant
import java.util.UUID
import org.springframework.data.domain.Limit
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class QuestionReadService(
    private val questionRepository: JpaQuestionRepository,
    private val guessRepository: JpaGuessRepository,
    private val branchMemberRepository: JpaBranchMemberRepository,
    private val branchMemberReadService: BranchMemberReadService,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    fun getQuestion(inviteCode: String, authorization: String?, questionId: UUID): QuestionResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)
        val question = questionRepository.findByIdAndBranchId(questionId, me.branchId)
            ?: throw BusinessException(ErrorCode.QUESTION_NOT_FOUND)

        return getQuestionSeenBy(me, question, Instant.now(clock))
    }

    fun getQuestionSeenBy(viewer: BranchMemberEntity, question: QuestionEntity, now: Instant): QuestionResponse =
        QuestionResponse.of(
            question = question,
            viewer = viewer,
            members = branchMemberRepository.findAllByBranchIdOrderByJoinedAt(question.branchId),
            guesses = guessRepository.findAllByQuestionId(question.id),
            now = now,
        )

    fun getRecentQuestions(branchId: UUID): List<QuestionEntity> =
        questionRepository.findAllByBranchIdOrderByAskedAtDesc(branchId, Limit.of(RECENT_QUESTIONS))

    /** 앞 질문이 끝나야 다음 질문을 올리므로 마지막 질문만 보면 된다. */
    fun hasOpenQuestion(member: BranchMemberEntity, now: Instant): Boolean =
        questionRepository.findFirstByBranchIdAndAskerIdOrderByAskedAtDesc(member.branchId, member.id)
            ?.let { it.statusAt(now) !in FINISHED } ?: false

    /** 공개된 질문 전부에서 얻은 점수. 점수가 없는 사람은 들어 있지 않다. */
    fun getScores(branchId: UUID, now: Instant): Map<UUID, Int> =
        (guessRepository.countCorrectByGuesser(branchId, now) + guessRepository.countFooledBySubstitute(branchId, now))
            .groupingBy { it.memberId }
            .fold(0) { sum, points -> sum + points.points.toInt() }

    private companion object {
        const val RECENT_QUESTIONS = 50
        val FINISHED = setOf(QuestionStatus.REVEALED, QuestionStatus.CLOSED)
    }
}
