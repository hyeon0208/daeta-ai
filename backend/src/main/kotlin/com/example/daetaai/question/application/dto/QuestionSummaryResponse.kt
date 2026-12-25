package com.example.daetaai.question.application.dto

import com.example.daetaai.question.domain.Department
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
)
