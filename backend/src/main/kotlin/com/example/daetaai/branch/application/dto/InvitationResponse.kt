package com.example.daetaai.branch.application.dto

import com.example.daetaai.branch.domain.BranchEntity

data class InvitationResponse(
    val branchName: String,
    val memberCount: Int,
    val full: Boolean,
) {
    companion object {
        fun of(branch: BranchEntity, memberCount: Int): InvitationResponse =
            InvitationResponse(
                branchName = branch.name,
                memberCount = memberCount,
                full = memberCount >= BranchEntity.MAX_MEMBERS,
            )
    }
}
