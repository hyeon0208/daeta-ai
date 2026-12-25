package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.SentenceEntity
import com.example.daetaai.novel.domain.SentenceLength
import java.util.UUID

/** [finishedNovelId]는 이 문장으로 소설이 완성됐을 때만 있다. */
data class AddSentenceResponse(
    val filledLength: Int,
    val finishedNovelId: UUID?,
) {
    companion object {
        /** 나중에 다시 물어도 같은 답이 되도록, 지금 소설이 아니라 [sentence]까지의 문장으로 정한다. */
        fun of(novel: NovelEntity, sentence: SentenceEntity, sentences: List<SentenceEntity>): AddSentenceResponse =
            AddSentenceResponse(
                filledLength = sentences.filter { it.position <= sentence.position }.sumOf { SentenceLength.of(it.text) },
                finishedNovelId = novel.id.takeIf { novel.finishedAt != null && sentence.position == sentences.maxOf { it.position } },
            )
    }
}
