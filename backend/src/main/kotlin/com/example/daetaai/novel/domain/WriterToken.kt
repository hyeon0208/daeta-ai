package com.example.daetaai.novel.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.HexFormat

/** 쓴 사람 표. 원래 값은 만들 때 한 번만 내주고 [hash]만 저장한다. */
class WriterToken private constructor(
    val value: String,
) {
    val hash: String
        get() = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.toByteArray()))

    companion object {
        private const val BEARER = "Bearer "
        private const val BYTES = 32
        private val random = SecureRandom()

        fun issue(): WriterToken =
            WriterToken(Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(BYTES).also(random::nextBytes)))

        fun fromHeader(authorization: String?): WriterToken? =
            authorization
                ?.takeIf { it.startsWith(BEARER, ignoreCase = true) }
                ?.let { WriterToken(it.drop(BEARER.length).trim()) }
    }
}
