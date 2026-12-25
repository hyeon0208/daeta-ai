package com.example.daetaai.branch.domain

import java.security.SecureRandom

object InviteCode {
    // 메신저가 링크 끝의 기호를 링크에서 빼기도 해서 영문과 숫자만 쓴다. 62글자 22자리면 약 131비트다.
    private val letters = ('A'..'Z') + ('a'..'z') + ('0'..'9')
    private const val LENGTH = 22
    private val random = SecureRandom()

    fun create(): String =
        String(CharArray(LENGTH) { letters[random.nextInt(letters.size)] })
}
