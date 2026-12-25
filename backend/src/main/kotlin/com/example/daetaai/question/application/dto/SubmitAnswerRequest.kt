package com.example.daetaai.question.application.dto

import com.example.daetaai.support.validation.MultiLineText
import com.example.daetaai.support.validation.NoPersonalInfo
import jakarta.validation.constraints.Size

data class SubmitAnswerRequest(
    @field:Size(min = 1, max = 1000)
    @field:MultiLineText
    @field:NoPersonalInfo
    val text: String,
)
