package com.example.daetaai.support.validation

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.longs.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlin.time.measureTime

class NoPersonalInfoValidatorTest : BehaviorSpec() {
    private val validator = NoPersonalInfoValidator()

    init {
        given("형식이 분명한 개인정보가 든 글") {
            then("거절한다") {
                listOf(
                    "내 번호는 010-1234-5678이야",
                    "010 1234 5678",
                    "010.1234.5678",
                    "01012345678",
                    "011-234-5678",
                    "+82 10-1234-5678",
                    "+82 (0)10-1234-5678",
                    "821012345678",
                    "번호 12\n010-1234-5678",
                    "010\u200B1234\u200B5678",
                    "０１０－１２３４－５６７８",
                    "010ㅡ1234ㅡ5678",
                    "010ー1234ー5678",
                    "010一1234一5678",
                    "010ㅣ1234ㅣ5678",
                    "010丨1234丨5678",
                    "٠١٠-١٢٣٤-٥٦٧٨",
                    "𝟎𝟏𝟎-𝟏𝟐𝟑𝟒-𝟓𝟔𝟕𝟖",
                    "०१०-१२३४-५६७८",
                    "0082-10-1234-5678",
                    "0082 2 123 4567",
                    "02ㅡ123ㅡ4567",
                    "02)123-4567",
                    "031-1234-5678",
                    "070 1234 5678",
                    "0507-1234-5678",
                    "+82 2 123 4567",
                    "minji.kim@mail.example.co.kr로 보내",
                    "민지@naver.com",
                    "a@naver。com",
                    "990101-1234567",
                    "9901011234567",
                    "990101-2******",
                    "900101-5234567",
                ).forEach { withClue(it) { validator.isValid(it, null) shouldBe false } }
            }
        }

        given("숫자나 골뱅이가 든 평범한 글") {
            then("막지 않는다") {
                listOf(
                    "2026-12-25 19:30에 보자",
                    "20261225",
                    "1588-1234",
                    "109에 전화해",
                    "가격은 1,234,567원",
                    "점수 02-10, 03-12",
                    "주문 번호 2026122500012345",
                    "0.123456789",
                    "@민지 밥 먹었어?",
                    "3.5@4.0",
                ).forEach { withClue(it) { validator.isValid(it, null) shouldBe true } }
            }
        }

        given("일부러 길게 만든 글") {
            then("오래 걸리지 않는다") {
                listOf("a".repeat(1_000_000), "a@".repeat(500_000), "0 ".repeat(500_000), "a@" + "b-".repeat(500_000)).forEach {
                    measureTime { validator.isValid(it, null) shouldBe true }.inWholeSeconds shouldBeLessThan 5
                }
            }
        }
    }
}
