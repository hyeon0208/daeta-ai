package com.example.daetaai.branch.application.dto

import com.example.daetaai.branch.domain.BranchEntity
import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.branch.domain.MemberToken
import java.util.UUID

data class MembershipResponse(
    val inviteCode: String,
    val memberId: UUID,
    val memberToken: String,
) {
    companion object {
        fun of(branch: BranchEntity, member: BranchMemberEntity, token: MemberToken): MembershipResponse =
            MembershipResponse(
                inviteCode = branch.inviteCode,
                memberId = member.id,
                memberToken = token.value,
            )
    }
}
