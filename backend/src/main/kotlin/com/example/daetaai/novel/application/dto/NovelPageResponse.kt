package com.example.daetaai.novel.application.dto

data class NovelPageResponse(
    val novels: List<NovelSummaryResponse>,
    val hasNext: Boolean,
)
