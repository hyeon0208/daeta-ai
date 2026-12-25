package com.example.daetaai.branch.application

import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.branch.domain.MemberToken
import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.branch.infrastructure.JpaBranchRepository
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import org.springframework.stereotype.Service

@Service
class BranchMemberReadService(
    private val branchRepository: JpaBranchRepository,
    private val branchMemberRepository: JpaBranchMemberRepository,
) {
    /** 구성원 표를 낸 사람이 누구인지. 이 지점의 표가 아니면 거절한다. */
    fun getMember(inviteCode: String, authorization: String?): BranchMemberEntity {
        val branch = branchRepository.findByInviteCode(inviteCode) ?: throw BusinessException(ErrorCode.BRANCH_NOT_FOUND)
        val token = MemberToken.fromHeader(authorization) ?: throw BusinessException(ErrorCode.MEMBER_REQUIRED)

        return branchMemberRepository.findByBranchIdAndTokenHash(branch.id, token.hash)
            ?: throw BusinessException(ErrorCode.MEMBER_REQUIRED)
    }
}
