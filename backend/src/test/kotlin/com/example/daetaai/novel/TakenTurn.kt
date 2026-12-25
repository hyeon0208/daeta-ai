package com.example.daetaai.novel

data class TakenTurn(
    val turnId: String,
    val previousSentence: String,
    val filledLength: Int,
    val endsAt: String,
    val lastTurn: Boolean,
)
