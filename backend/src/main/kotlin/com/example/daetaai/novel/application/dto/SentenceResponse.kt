package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.SentenceEntity
import java.util.UUID

/** 쓴 사람은 싣지 않는다. [mine]은 부른 사람 자신의 것만 알려 준다. */
data class SentenceResponse(
    val text: String,
    val mine: Boolean,
    val prepared: Boolean,
) {
    companion object {
        fun of(sentence: SentenceEntity, readerId: UUID?): SentenceResponse =
            SentenceResponse(
                text = sentence.text,
                mine = readerId != null && sentence.writerId == readerId,
                prepared = sentence.isPrepared,
            )
    }
}
