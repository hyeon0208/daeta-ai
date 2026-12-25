package com.example.daetaai.support.text

import java.text.Normalizer

object VisibleText {
    // 유니코드의 Default_Ignorable_Code_Point 전체(Java 정규식에 이름이 없어 범위를 적는다)와, 빈칸처럼 보이는 빈 점자 U+2800.
    // https://www.unicode.org/Public/UCD/latest/ucd/DerivedCoreProperties.txt
    private val invisible = Regex(
        "[\\p{Cf}\\u2800\\u00AD\\u034F\\u061C\\u115F\\u1160\\u17B4\\u17B5\\u180B-\\u180F\\u200B-\\u200F\\u202A-\\u202E" +
            "\\u2060-\\u206F\\u3164\\uFE00-\\uFE0F\\uFEFF\\uFFA0\\uFFF0-\\uFFF8" +
            "\\x{1BCA0}-\\x{1BCA3}\\x{1D173}-\\x{1D17A}\\x{E0000}-\\x{E0FFF}]",
    )
    private val whitespace = Regex("[\\s\\p{Z}]")

    /** 전각과 반각처럼 모양만 다른 글자를 하나로 맞추고 보이지 않는 글자를 뺀다. */
    fun of(text: String): String =
        // 한글 채움 문자 U+3164는 NFKC를 거치면 U+1160이 되므로 맞춘 다음에 뺀다.
        Normalizer.normalize(text, Normalizer.Form.NFKC).replace(invisible, "")

    fun withoutWhitespace(text: String): String =
        of(text).replace(whitespace, "")
}
