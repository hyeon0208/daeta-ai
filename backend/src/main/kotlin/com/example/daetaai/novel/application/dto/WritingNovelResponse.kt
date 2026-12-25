package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.SentenceEntity

/** 아직 쓰는 중인 소설. 내가 쓴 것과 찬 정도 말고는 id도 싣지 않는다. */
data class WritingNovelResponse(
    val mySentences: List<String>,
    val filledLength: Int,
) {
    companion object {
        fun of(novel: NovelEntity, mine: List<SentenceEntity>): WritingNovelResponse =
            WritingNovelResponse(mySentences = mine.sortedBy { it.position }.map { it.text }, filledLength = novel.filledLength)
    }
}
