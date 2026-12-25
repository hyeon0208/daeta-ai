package com.example.daetaai.novel.api

import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import io.kotest.matchers.shouldBe
import java.time.Duration

class AddSentenceTest : BaseNovelTest() {
    init {
        given("자리를 받은 사람이") {
            listOf("다섯글자임" to "5자", "가".repeat(80) to "80자", "😀".repeat(80) to "이모지 80개", "  다섯글자임  " to "앞뒤 공백을 빼면 5자").forEach { (text, name) ->
                then("$name 문장을 보내면 받고, 다음 사람은 그 문장을 본다") {
                    val calls = freshNovels()
                    val (me, next) = calls.writer() to calls.writer()
                    calls.add(me, calls.turn(me).turnId, text).status shouldBe 200

                    calls.turn(next).previousSentence shouldBe text.trim()
                }
            }

            listOf(
                "네글자임" to "4자",
                "    네글자임    " to "공백을 빼면 4자",
                "가".repeat(81) to "81자",
                "😀".repeat(81) to "이모지 81개",
                "첫 줄이다.\n둘째 줄이다." to "줄바꿈",
                "\u200B".repeat(10) to "보이지 않는 글자",
            ).forEach { (text, name) ->
                then("$name 글을 보내면 거절하고 자리는 남는다") {
                    val calls = freshNovels()
                    val me = calls.writer()
                    val turn = calls.turn(me)

                    calls.add(me, turn.turnId, text).shouldRefuse(400, "INVALID_REQUEST")
                    calls.turn(me) shouldBe turn
                }
            }

            listOf("내 번호는 010-1234-5678이다.", "메일은 someone@example.com으로 보내라.").forEach { text ->
                then("개인정보가 든 글은 거절한다: $text") {
                    val calls = freshNovels()
                    val me = calls.writer()

                    calls.add(me, calls.turn(me).turnId, text).shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED")
                }
            }
        }

        given("쓸 수 없는 자리로 보내면") {
            then("남의 자리는 거절한다") {
                val calls = freshNovels()
                val (me, other) = calls.writer() to calls.writer()

                calls.add(other, calls.turn(me).turnId, "남의 자리에 쓴다.").shouldRefuse(409, "TURN_ENDED")
            }

            then("5분 직전은 받고 5분이 되면 거절한다") {
                val calls = freshNovels()
                val (early, late) = calls.writer() to calls.writer()
                val (first, second) = calls.turn(early) to calls.turn(late)

                clock.advance(Duration.ofMinutes(5).minusSeconds(1))
                calls.add(early, first.turnId, "아슬아슬하게 썼다.").status shouldBe 200
                clock.advance(Duration.ofSeconds(1))
                calls.add(late, second.turnId, "한 발 늦게 썼다.").shouldRefuse(409, "TURN_ENDED")
            }

            then("이미 쓴 자리에 다른 문장은 거절한다") {
                val calls = freshNovels()
                val me = calls.writer()
                val turn = calls.turn(me)
                calls.add(me, turn.turnId, "처음 쓴 문장이다.").status shouldBe 200

                calls.add(me, turn.turnId, "마음이 바뀌었다.").shouldRefuse(409, "TURN_ENDED")
            }

            then("내놓은 자리는 거절한다") {
                val calls = freshNovels()
                val me = calls.writer()
                val turn = calls.turn(me)
                calls.skip(me, turn.turnId).status shouldBe 200

                calls.add(me, turn.turnId, "내놓은 자리에 쓴다.").shouldRefuse(409, "TURN_ENDED")
            }
        }
    }
}
