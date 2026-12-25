package com.example.daetaai.question.application.dto

import com.example.daetaai.branch.domain.BranchMemberEntity
import java.util.UUID

data class CandidateResponse(
    val memberId: UUID,
    val nickname: String,
) {
    companion object {
        fun from(member: BranchMemberEntity): CandidateResponse =
            CandidateResponse(memberId = member.id, nickname = member.nickname)
    }
}
