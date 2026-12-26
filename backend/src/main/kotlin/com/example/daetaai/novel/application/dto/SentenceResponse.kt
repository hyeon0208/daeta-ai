package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.SentenceEntity
import java.util.UUID

/** 쓴 사람은 싣지 않는다. [mine]은 부른 사람 자신의 것만 알려 준다. 가린 문장은 [text]가 없다. */
data class SentenceResponse(
    val text: String?,
    val mine: Boolean,
    val prepared: Boolean,
    val state: SentenceState,
) {
    companion object {
        fun of(sentence: SentenceEntity, readerId: UUID?): SentenceResponse {
            val state = SentenceState.from(sentence.reviewState)

            return SentenceResponse(
                text = sentence.text.takeIf { state == SentenceState.SHOWN },
                mine = readerId != null && sentence.writerId == readerId,
                prepared = sentence.isPrepared,
                state = state,
            )
        }
    }
}
