package com.example.daetaai.branch.application

import com.example.daetaai.branch.application.dto.JoinBranchRequest
import com.example.daetaai.branch.application.dto.MembershipResponse
import com.example.daetaai.branch.application.dto.OpenBranchRequest
import com.example.daetaai.branch.domain.BranchEntity
import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.branch.domain.MemberToken
import com.example.daetaai.branch.infrastructure.JpaBranchMemberRepository
import com.example.daetaai.branch.infrastructure.JpaBranchRepository
import com.example.daetaai.support.error.BusinessException
import com.example.daetaai.support.error.ErrorCode
import java.time.Clock
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class BranchWriteService(
    private val branchRepository: JpaBranchRepository,
    private val branchMemberRepository: JpaBranchMemberRepository,
    private val clock: Clock,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun openBranch(request: OpenBranchRequest): MembershipResponse {
        val now = Instant.now(clock)
        val branch = branchRepository.save(BranchEntity(name = request.branchName, openedAt = now))
        val membership = addMember(branch, request.nickname, owner = true, now = now)
        logger.info("event=branch_opened")

        return membership
    }

    /** 지점 한 줄을 잠근 채 인원과 닉네임을 확인해서, 동시에 들어와도 정원과 닉네임이 지켜진다. */
    fun joinBranch(inviteCode: String, request: JoinBranchRequest): MembershipResponse {
        val branch = branchRepository.findForUpdateByInviteCode(inviteCode) ?: throw BusinessException(ErrorCode.BRANCH_NOT_FOUND)
        if (branchMemberRepository.countByBranchId(branch.id) >= BranchEntity.MAX_MEMBERS) {
            throw BusinessException(ErrorCode.BRANCH_FULL)
        }
        if (branchMemberRepository.existsByBranchIdAndNicknameKey(branch.id, BranchMemberEntity.nicknameKeyOf(request.nickname))) {
            throw BusinessException(ErrorCode.NICKNAME_TAKEN)
        }

        val now = Instant.now(clock)
        branch.recordActivity(now)
        val membership = addMember(branch, request.nickname, owner = false, now = now)
        logger.info("event=branch_joined")

        return membership
    }

    private fun addMember(branch: BranchEntity, nickname: String, owner: Boolean, now: Instant): MembershipResponse {
        val token = MemberToken.issue()
        val member = branchMemberRepository.save(
            BranchMemberEntity(branchId = branch.id, nickname = nickname, owner = owner, token = token, joinedAt = now),
        )

        return MembershipResponse.of(branch, member, token)
    }
}
