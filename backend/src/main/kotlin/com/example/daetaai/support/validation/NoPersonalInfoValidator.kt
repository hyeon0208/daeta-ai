package com.example.daetaai.support.validation

import com.example.daetaai.support.text.VisibleText
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class NoPersonalInfoValidator : ConstraintValidator<NoPersonalInfo, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean {
        val text = VisibleText.of(value ?: return true)
        return shapes.none { it.containsMatchIn(text) }
    }

    private companion object {
        // 줄표 대신 쓰는 ㅡ, ー, 一는 유니코드에서 글자라 따로 넣는다. ㅡ(U+3161)는 NFKC를 거치면 U+1173이 된다.
        const val SEPARATOR = """[[^\p{L}\p{N}]\u1173\u30FC\u4E00]"""
        const val GAP = "$SEPARATOR{1,3}"
        const val MAYBE_GAP = "$SEPARATOR{0,3}"
        const val AREA = """(?:2|[3-6]\d|70|50\d)"""

        val shapes = listOf(
            // 휴대전화
            Regex("""(?<!\d)(?:0|(?:\+|00)?82${MAYBE_GAP}0?$MAYBE_GAP)1[016-9]$MAYBE_GAP\d{3,4}$MAYBE_GAP\d{4}(?!\d)"""),
            // 지역·인터넷 전화. 구분 기호가 없으면 평범한 숫자와 가릴 수 없어 국가 번호가 있을 때만 본다.
            Regex("""(?<!\d)0$AREA$GAP\d{3,4}$MAYBE_GAP\d{4}(?!\d)"""),
            Regex("""(?:\+|(?<!\d)00)82${MAYBE_GAP}0?$MAYBE_GAP$AREA$MAYBE_GAP\d{3,4}$MAYBE_GAP\d{4}(?!\d)"""),
            // 이메일. 앞은 한 글자만 봐서 긴 글에서도 느려지지 않는다.
            Regex("""\S@[\w-]++\.[A-Za-z]{2}"""),
            // 주민등록번호와 외국인등록번호. 2020년 뒤 번호는 검증 숫자가 안 맞을 수 있어 생년월일만 본다.
            Regex("""(?<!\d)\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\d|3[01])$MAYBE_GAP[1-8][\d*]{6}(?!\d)"""),
        )
    }
}
