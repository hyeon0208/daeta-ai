package com.example.daetaai.branch.application

import com.example.daetaai.branch.application.dto.BranchResponse
import com.example.daetaai.branch.application.dto.InvitationResponse
import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.branch.infrastructure.JpaBranchRepository
import com.example.daetaai.question.application.QuestionReadService
import com.example.daetaai.question.application.dto.QuestionSummaryResponse
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import java.time.Clock
import java.time.Instant
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BranchReadService(
    private val branchRepository: JpaBranchRepository,
    private val branchMemberRepository: JpaBranchMemberRepository,
    private val branchMemberReadService: BranchMemberReadService,
    private val questionReadService: QuestionReadService,
    private val clock: Clock,
) {
    @Transactional(readOnly = true)
    fun getInvitation(inviteCode: String): InvitationResponse {
        val branch = branchRepository.findByInviteCode(inviteCode) ?: throw BusinessException(ErrorCode.BRANCH_NOT_FOUND)

        return InvitationResponse.of(branch, branchMemberRepository.countByBranchId(branch.id))
    }

    @Transactional(readOnly = true)
    fun getBranch(inviteCode: String, authorization: String?): BranchResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)

        // 질문을 먼저 읽는다. 구성원을 먼저 읽으면 그사이 들어와 질문한 사람을 목록에서 찾지 못한다.
        val questions = questionReadService.getRecentQuestions(me.branchId)
        val members = branchMemberRepository.findAllByBranchIdOrderByJoinedAt(me.branchId)
        val now = Instant.now(clock)

        return BranchResponse.of(
            branch = branchRepository.getReferenceById(me.branchId),
            me = me,
            members = members,
            scores = questionReadService.getScores(me.branchId, now),
            hasOpenQuestion = questionReadService.hasOpenQuestion(me, now),
            questions = questions.map { QuestionSummaryResponse.of(it, members, now) },
        )
    }
}
