package com.example.daetaai.novel.domain

/** 신고와 운영자의 처리. [KEPT]는 운영자가 되살린 것이라 다시 신고해도 가리지 않는다. */
enum class ReviewState {
    NONE,
    REPORTED,
    KEPT,
    REMOVED,
}
