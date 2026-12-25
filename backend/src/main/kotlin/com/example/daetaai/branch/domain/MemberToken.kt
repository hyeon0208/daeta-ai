package com.example.daetaai.branch.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.HexFormat

/** 구성원 표(docs/adr/0001). 원래 값은 들어올 때 한 번만 내주고 [hash]만 저장한다. */
class MemberToken private constructor(
    val value: String,
) {
    val hash: String
        get() = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.toByteArray()))

    companion object {
        private const val BEARER = "Bearer "
        private const val BYTES = 32
        private val random = SecureRandom()

        fun issue(): MemberToken =
            MemberToken(Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(BYTES).also(random::nextBytes)))

        fun fromHeader(authorization: String?): MemberToken? =
            authorization
                ?.takeIf { it.startsWith(BEARER, ignoreCase = true) }
                ?.let { MemberToken(it.drop(BEARER.length).trim()) }
    }
}
