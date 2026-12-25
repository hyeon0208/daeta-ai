package com.example.daetaai.branch.application

import com.example.daetaai.branch.application.dto.BranchResponse
import com.example.daetaai.branch.application.dto.InvitationResponse
import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.branch.infrastructure.JpaBranchRepository
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BranchReadService(
    private val branchRepository: JpaBranchRepository,
    private val branchMemberRepository: JpaBranchMemberRepository,
    private val branchMemberReadService: BranchMemberReadService,
) {
    @Transactional(readOnly = true)
    fun getInvitation(inviteCode: String): InvitationResponse {
        val branch = branchRepository.findByInviteCode(inviteCode) ?: throw BusinessException(ErrorCode.BRANCH_NOT_FOUND)

        return InvitationResponse.of(branch, branchMemberRepository.countByBranchId(branch.id))
    }

    @Transactional(readOnly = true)
    fun getBranch(inviteCode: String, authorization: String?): BranchResponse {
        val me = branchMemberReadService.getMember(inviteCode, authorization)

        return BranchResponse.of(
            branch = branchRepository.getReferenceById(me.branchId),
            me = me,
            members = branchMemberRepository.findAllByBranchIdOrderByJoinedAt(me.branchId),
        )
    }
}
