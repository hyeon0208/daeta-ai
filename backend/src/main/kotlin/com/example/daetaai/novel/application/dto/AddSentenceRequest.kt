package com.example.daetaai.novel.application.dto

import com.example.daetaai.support.validation.NoPersonalInfo
import com.example.daetaai.support.validation.OneLineName

/** 길이는 소설이 얼마나 찼는지에 따라 달라 서비스가 본다. */
data class AddSentenceRequest(
    @field:OneLineName
    @field:NoPersonalInfo
    val text: String,
)
