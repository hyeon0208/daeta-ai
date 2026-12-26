package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.SentenceEntity

/** 신고한 뒤의 상태. 가리지 않는 문장이면 그대로 [SentenceState.SHOWN]이다. */
data class ReportSentenceResponse(
    val state: SentenceState,
) {
    companion object {
        fun from(sentence: SentenceEntity): ReportSentenceResponse =
            ReportSentenceResponse(state = SentenceState.from(sentence.reviewState))
    }
}
