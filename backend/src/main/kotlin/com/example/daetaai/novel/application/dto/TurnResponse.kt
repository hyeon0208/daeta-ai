package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.NovelEntity
import com.example.daetaai.novel.domain.SentenceEntity
import com.example.daetaai.novel.domain.TurnEntity
import java.time.Instant
import java.util.UUID

/** 쓰는 사람이 아는 전부. 소설 id도 싣지 않는다: 앞 내용으로 가는 길이 된다. */
data class TurnResponse(
    val turnId: UUID,
    val previousSentence: String,
    val filledLength: Int,
    val endsAt: Instant,
    val lastTurn: Boolean,
) {
    companion object {
        fun of(turn: TurnEntity, novel: NovelEntity, previous: SentenceEntity): TurnResponse =
            TurnResponse(
                turnId = turn.id,
                previousSentence = previous.text,
                filledLength = novel.filledLength,
                endsAt = turn.endsAt,
                lastTurn = novel.isLastTurn,
            )
    }
}
