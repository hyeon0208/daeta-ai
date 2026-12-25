package com.example.daetaai.novel.domain

/** 문장의 글자 수. 앞뒤 공백을 빼고 유니코드 코드 포인트로 센다. 화면(sentence.ts)도 같은 규칙으로 센다. */
object SentenceLength {
    const val SHORTEST = 5
    const val LONGEST = 80

    fun of(text: String): Int =
        text.trim().let { it.codePointCount(0, it.length) }
}
