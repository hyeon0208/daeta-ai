package com.example.daetaai.question.application.dto

import com.example.daetaai.branch.domain.BranchMemberEntity
import com.example.daetaai.question.domain.Department
import com.example.daetaai.question.domain.QuestionEntity
import com.example.daetaai.question.domain.QuestionStatus
import java.time.Instant
import java.util.UUID

data class QuestionSummaryResponse(
    val questionId: UUID,
    val text: String,
    val department: Department,
    val status: QuestionStatus,
    val askerNickname: String,
    val createdAt: Instant,
) {
    companion object {
        fun of(question: QuestionEntity, members: List<BranchMemberEntity>, now: Instant): QuestionSummaryResponse =
            QuestionSummaryResponse(
                questionId = question.id,
                text = question.text,
                department = question.department,
                status = question.statusAt(now),
                askerNickname = members.single { it.id == question.askerId }.nickname,
                createdAt = question.askedAt,
            )
    }
}
