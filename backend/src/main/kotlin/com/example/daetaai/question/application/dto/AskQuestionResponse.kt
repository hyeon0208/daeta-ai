package com.example.daetaai.question.application.dto

import com.example.daetaai.question.domain.QuestionEntity
import java.util.UUID

data class AskQuestionResponse(
    val questionId: UUID,
) {
    companion object {
        fun from(question: QuestionEntity): AskQuestionResponse =
            AskQuestionResponse(questionId = question.id)
    }
}
