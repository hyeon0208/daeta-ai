package com.example.daetaai.question.application.dto

import com.example.daetaai.question.domain.Department
import com.example.daetaai.question.domain.RevealDelay
import com.example.daetaai.support.validation.MultiLineText
import com.example.daetaai.support.validation.NoPersonalInfo
import jakarta.validation.constraints.Size

data class AskQuestionRequest(
    @field:Size(min = 1, max = 300)
    @field:MultiLineText
    @field:NoPersonalInfo
    val text: String,
    val department: Department,
    /** 안 보내면 24시간. JSON 읽기가 생성자 기본값을 쓰지 않아 null로 받는다. */
    val revealDelay: RevealDelay?,
)
