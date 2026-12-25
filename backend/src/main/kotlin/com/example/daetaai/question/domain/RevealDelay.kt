package com.example.daetaai.question.domain

import java.time.Duration

/** 답변 뒤 정체 공개까지. */
enum class RevealDelay(
    val duration: Duration,
) {
    TEN_MINUTES(Duration.ofMinutes(10)),
    ONE_HOUR(Duration.ofHours(1)),
    ONE_DAY(Duration.ofHours(24)),
}
