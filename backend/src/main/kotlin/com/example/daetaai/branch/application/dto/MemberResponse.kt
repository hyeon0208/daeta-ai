package com.example.daetaai.branch.application.dto

import com.example.daetaai.branch.domain.BranchMemberEntity
import java.util.UUID

data class MemberResponse(
    val memberId: UUID,
    val nickname: String,
    val owner: Boolean,
    val score: Int,
) {
    companion object {
        fun of(member: BranchMemberEntity, score: Int): MemberResponse =
            MemberResponse(
                memberId = member.id,
                nickname = member.nickname,
                owner = member.owner,
                score = score,
            )
    }
}
