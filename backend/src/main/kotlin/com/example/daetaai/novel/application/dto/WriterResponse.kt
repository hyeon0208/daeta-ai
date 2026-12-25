package com.example.daetaai.novel.application.dto

import com.example.daetaai.novel.domain.WriterToken

data class WriterResponse(
    val writerToken: String,
) {
    companion object {
        fun from(token: WriterToken): WriterResponse =
            WriterResponse(writerToken = token.value)
    }
}
