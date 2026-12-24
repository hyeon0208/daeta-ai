package com.example.daetaai.support.error

data class ErrorResponse(
    val code: String,
    val message: String,
    val traceId: String,
)
