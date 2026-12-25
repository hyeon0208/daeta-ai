package com.example.daetaai.novel.api

import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.Duration

class TakeTurnTest : BaseNovelTest() {
    init {
        given("쓸 소설이 하나도 없을 때") {
            then("준비한 첫 문장으로 새 소설을 만들어 5분을 준다") {
                val calls = freshNovels()
                val turn = calls.turn(calls.writer())

                turn.previousSentence.length shouldBeInRange 5..80
                turn.filledLength shouldBe turn.previousSentence.length
                turn.endsAt shouldBe (clock.instant() + Duration.ofMinutes(5)).toString()
                turn.lastTurn shouldBe false
            }
        }

        given("쓸 수 있는 소설이 여럿일 때") {
            then("가장 많이 찬 소설을 준다") {
                val calls = freshNovels()
                val (one, two, three) = List(3) { calls.writer() }
                val (first, second) = calls.turn(one) to calls.turn(two)
                calls.add(one, first.turnId, "짧은 문장이다.").status shouldBe 200
                calls.add(two, second.turnId, "나".repeat(80)).status shouldBe 200

                calls.turn(three).previousSentence shouldBe "나".repeat(80)
            }

            then("내가 마지막으로 쓴 소설은 많이 찼어도 주지 않는다") {
                val calls = freshNovels()
                val me = calls.writer()
                calls.write(me, "내가 방금 쓴 문장이다.")

                calls.turn(me).previousSentence shouldNotBe "내가 방금 쓴 문장이다."
            }

            then("다른 사람이 이어 쓴 뒤에는 다시 받는다") {
                val calls = freshNovels()
                val (me, other) = calls.writer() to calls.writer()
                calls.write(me, "내가 방금 쓴 문장이다.")
                calls.write(other, "그 뒤를 남이 이었다.")

                calls.turn(me).previousSentence shouldBe "그 뒤를 남이 이었다."
            }
        }

        given("남이 자리를 잡고 있을 때") {
            then("5분이 되기 전에는 다른 소설을 받고, 5분이 되면 그 소설을 받는다") {
                val calls = freshNovels()
                val (one, holder, early, late) = List(4) { calls.writer() }
                calls.write(one, "가장 많이 찬 소설의 문장이다. 길게 써서 앞선다.")
                calls.turn(holder).previousSentence shouldBe "가장 많이 찬 소설의 문장이다. 길게 써서 앞선다."

                clock.advance(Duration.ofMinutes(5).minusSeconds(1))
                calls.turn(early).previousSentence shouldNotBe "가장 많이 찬 소설의 문장이다. 길게 써서 앞선다."
                clock.advance(Duration.ofSeconds(1))
                calls.turn(late).previousSentence shouldBe "가장 많이 찬 소설의 문장이다. 길게 써서 앞선다."
            }
        }

        given("쓰지 않고 5분을 넘기면") {
            then("나는 1시간 동안 그 소설을 받지 않는다") {
                val calls = freshNovels()
                val (one, me) = calls.writer() to calls.writer()
                val text = "가장 많이 찬 소설의 문장이다. 길게 써서 앞선다."
                calls.write(one, text)
                calls.turn(me).previousSentence shouldBe text

                clock.advance(Duration.ofMinutes(5))
                calls.turn(me).previousSentence shouldNotBe text
                clock.advance(Duration.ofHours(1))
                calls.turn(me).previousSentence shouldBe text
            }
        }

        given("자리를 둔 채") {
            then("다시 부르거나 새로고침하면 같은 자리다") {
                val calls = freshNovels()
                val me = calls.writer()
                val turn = calls.turn(me)
                clock.advance(Duration.ofMinutes(1))

                calls.turn(me) shouldBe turn
                calls.current(me).let(NovelCalls::turnOf) shouldBe turn
            }

            then("5분이 지나면 새로고침해도 자리가 없다") {
                val calls = freshNovels()
                val me = calls.writer()
                calls.turn(me)
                clock.advance(Duration.ofMinutes(5))

                calls.current(me).shouldRefuse(404, "TURN_NOT_FOUND")
            }
        }

        given("다른 소설 받기를 누르면") {
            then("자리를 내놓아 남이 받고, 나는 1시간 동안 그 소설을 받지 않는다") {
                val calls = freshNovels()
                val (one, me, other) = List(3) { calls.writer() }
                val text = "가장 많이 찬 소설의 문장이다. 길게 써서 앞선다."
                calls.write(one, text)
                val turn = calls.turn(me)
                turn.previousSentence shouldBe text

                calls.skip(me, turn.turnId).let(NovelCalls::turnOf).previousSentence shouldNotBe text
                calls.turn(other).previousSentence shouldBe text

                clock.advance(Duration.ofHours(1).minusSeconds(1))
                calls.turn(me).previousSentence shouldNotBe text
                clock.advance(Duration.ofMinutes(5))
                calls.turn(me).previousSentence shouldBe text
            }

            then("한 시간에 6번째는 거절하고 잡은 자리는 그대로다. 한 시간이 지나면 다시 된다") {
                val calls = freshNovels()
                val me = calls.writer()
                var turn = calls.turn(me)
                repeat(5) { turn = calls.skip(me, turn.turnId).let(NovelCalls::turnOf) }

                calls.skip(me, turn.turnId).shouldRefuse(429, "SKIP_LIMIT")
                calls.turn(me) shouldBe turn

                clock.advance(Duration.ofHours(1))
                calls.skip(me, calls.turn(me).turnId).status shouldBe 200
            }

            then("끝난 자리나 남의 자리는 내놓을 수 없다") {
                val calls = freshNovels()
                val (me, other) = calls.writer() to calls.writer()
                val turn = calls.turn(me)

                calls.skip(other, turn.turnId).shouldRefuse(409, "TURN_ENDED")
                clock.advance(Duration.ofMinutes(5))
                calls.skip(me, turn.turnId).shouldRefuse(409, "TURN_ENDED")
            }
        }

        given("표가 없거나 모르는 표면") {
            then("자리를 주지 않는다") {
                val calls = freshNovels()

                calls.take(null).shouldRefuse(401, "WRITER_REQUIRED")
                calls.take("unknown").shouldRefuse(401, "WRITER_REQUIRED")
            }
        }
    }
}
