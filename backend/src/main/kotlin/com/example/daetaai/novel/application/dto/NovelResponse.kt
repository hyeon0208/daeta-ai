package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.SentenceEntity
import java.util.UUID

data class NovelResponse(
    val title: String,
    val writerCount: Int,
    val sentences: List<SentenceResponse>,
) {
    companion object {
        fun of(novel: NovelEntity, sentences: List<SentenceEntity>, readerId: UUID?): NovelResponse =
            NovelResponse(
                title = NovelSummaryResponse.titleOf(sentences.first()),
                writerCount = checkNotNull(novel.writerCount),
                sentences = sentences.map { SentenceResponse.of(it, readerId) },
            )
    }
}
