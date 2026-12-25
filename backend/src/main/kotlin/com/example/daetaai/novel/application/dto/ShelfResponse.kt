package com.example.daetaai.novel.application.dto

data class ShelfResponse(
    val finished: List<NovelSummaryResponse>,
    val writing: List<WritingNovelResponse>,
)
