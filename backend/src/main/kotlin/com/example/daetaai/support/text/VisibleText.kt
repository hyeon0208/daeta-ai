package com.example.daetaai.support.text

import java.text.Normalizer

object VisibleText {
    // \p{Cf}에 없지만 빈칸처럼 보이는 글자: 한글 채움 문자, 빈 점자, 결합 문자 이음, 글자 모양 선택자
    private val invisible = Regex("[\\p{Cf}\\u115F\\u1160\\u2800\\u034F\\uFE00-\\uFE0F]")
    private val whitespace = Regex("[\\s\\p{Z}]")

    /** 전각과 반각처럼 모양만 다른 글자를 하나로 맞추고 보이지 않는 글자를 뺀다. */
    fun of(text: String): String =
        // 한글 채움 문자 U+3164는 NFKC를 거치면 U+1160이 되므로 맞춘 다음에 뺀다.
        Normalizer.normalize(text, Normalizer.Form.NFKC).replace(invisible, "")

    fun withoutWhitespace(text: String): String =
        of(text).replace(whitespace, "")
}
