package com.example.daetaai.branch.application.dto

import com.example.daetaai.branch.domain.BranchEntity
import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.question.application.dto.QuestionSummaryResponse
import java.util.UUID

data class BranchResponse(
    val branchName: String,
    val myMemberId: UUID,
    val members: List<MemberResponse>,
    val membersNeeded: Int,
    val canAsk: Boolean,
    val questions: List<QuestionSummaryResponse>,
) {
    companion object {
        fun of(
            branch: BranchEntity,
            me: BranchMemberEntity,
            members: List<BranchMemberEntity>,
            scores: Map<UUID, Int>,
            hasOpenQuestion: Boolean,
            questions: List<QuestionSummaryResponse>,
        ): BranchResponse =
            BranchResponse(
                branchName = branch.name,
                myMemberId = me.id,
                members = members.map { MemberResponse.of(it, score = scores[it.id] ?: 0) },
                membersNeeded = (BranchEntity.MIN_MEMBERS_TO_ASK - members.size).coerceAtLeast(0),
                canAsk = members.size >= BranchEntity.MIN_MEMBERS_TO_ASK && !hasOpenQuestion,
                questions = questions,
            )
    }
}
