package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.ReviewState

/** 읽는 사람에게 알리는 만큼만. 운영자가 되살렸다는 것은 알리지 않는다. */
enum class SentenceState {
    SHOWN,
    REPORTED,
    REMOVED,
    ;

    companion object {
        fun from(reviewState: ReviewState): SentenceState =
            when (reviewState) {
                ReviewState.NONE, ReviewState.KEPT -> SHOWN
                ReviewState.REPORTED -> REPORTED
                ReviewState.REMOVED -> REMOVED
            }
    }
}
