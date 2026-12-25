package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.SentenceEntity
import java.util.UUID

data class NovelSummaryResponse(
    val novelId: UUID,
    val title: String,
    val writerCount: Int,
) {
    companion object {
        fun of(novel: NovelEntity, first: SentenceEntity): NovelSummaryResponse =
            NovelSummaryResponse(novelId = novel.id, title = titleOf(first), writerCount = checkNotNull(novel.writerCount))

        private const val TITLE_LENGTH = 20

        fun titleOf(first: SentenceEntity): String =
            if (first.text.codePointCount(0, first.text.length) <= TITLE_LENGTH) {
                first.text
            } else {
                first.text.substring(0, first.text.offsetByCodePoints(0, TITLE_LENGTH)).trimEnd() + "…"
            }
    }
}
