package com.example.daetaai.novel.api

import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.novel.TakenTurn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.Duration
import java.time.OffsetDateTime
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

private const val TEXT = "가장 많이 찬 소설의 불쾌한 문장이다. 길게 써서 앞선다."

class ReportPreviousTest : BaseNovelTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("이어 쓰려고 받은 앞 문장을 신고하면") {
            then("다른 소설을 받고, 그 소설은 되살릴 때까지 아무도 받지 않는다") {
                val calls = freshNovels()
                val (one, me, early, late, afterwards) = List(5) { calls.writer() }
                calls.write(one, TEXT)
                val turn = calls.turn(me)
                turn.previousSentence shouldBe TEXT

                calls.reportTurn(me, turn).previousSentence shouldNotBe TEXT
                calls.turn(early).previousSentence shouldNotBe TEXT
                clock.advance(Duration.ofMinutes(30))
                calls.turn(late).previousSentence shouldNotBe TEXT

                jdbcTemplate.update("UPDATE sentence SET review_state = 'KEPT' WHERE review_state = 'REPORTED'") shouldBe 1
                calls.turn(afterwards).previousSentence shouldBe TEXT
            }

            then("신고 직전을 읽은 요청이 받지 못하게 소설의 자리를 신고 시각에서 5분 뒤까지 잡아 둔다") {
                val calls = freshNovels()
                val (one, me) = calls.writer() to calls.writer()
                calls.write(one, TEXT)
                val turn = calls.turn(me)
                clock.advance(Duration.ofMinutes(4))

                calls.reportTurn(me, turn)

                jdbcTemplate.queryForObject(
                    "SELECT n.held_until FROM novel n JOIN sentence s ON s.novel_id = n.id WHERE s.review_state = 'REPORTED'",
                    OffsetDateTime::class.java,
                )?.toInstant() shouldBe clock.instant() + Duration.ofMinutes(5)
            }

            then("답을 못 받아 다시 보내면 지금 잡고 있는 새 자리를 돌려준다") {
                val calls = freshNovels()
                val (one, me) = calls.writer() to calls.writer()
                calls.write(one, TEXT)
                val turn = calls.turn(me)
                val next = calls.reportTurn(me, turn)

                calls.reportTurn(me, turn) shouldBe next
            }
        }

        given("준비한 첫 문장이나 운영자가 되살린 문장이면") {
            then("가리지 않고 다른 소설만 준다") {
                val calls = freshNovels()
                val (one, me, other) = List(3) { calls.writer() }
                calls.write(one, TEXT)
                jdbcTemplate.update("UPDATE sentence SET review_state = 'KEPT' WHERE text = ?", TEXT)

                val prepared = calls.reportTurn(me, calls.turn(me))
                prepared.previousSentence shouldNotBe TEXT
                calls.reportTurn(me, prepared).previousSentence shouldNotBe prepared.previousSentence

                calls.turn(other).previousSentence shouldBe TEXT
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sentence WHERE review_state = 'REPORTED'", Int::class.java) shouldBe 0
            }
        }

        given("한 시간에") {
            then("신고는 5번까지고, 다른 소설 받기 횟수는 줄지 않는다") {
                val calls = freshNovels()
                val me = calls.writer()
                var turn = calls.turn(me)
                repeat(5) { turn = calls.reportTurn(me, turn) }

                calls.reportPrevious(me, turn.turnId).shouldRefuse(429, "REPORT_LIMIT")
                calls.turn(me) shouldBe turn
                repeat(5) { turn = calls.skip(me, turn.turnId).let(NovelCalls::turnOf) }
                calls.skip(me, turn.turnId).shouldRefuse(429, "SKIP_LIMIT")

                clock.advance(Duration.ofHours(1))
                calls.reportPrevious(me, calls.turn(me).turnId).status shouldBe 200
            }
        }

        given("내 자리가 아니거나 끝난 자리면") {
            then("거절하고 아무것도 가리지 않는다") {
                val calls = freshNovels()
                val (one, me, other) = List(3) { calls.writer() }
                calls.write(one, TEXT)
                val turn = calls.turn(me)

                calls.reportPrevious(other, turn.turnId).shouldRefuse(409, "TURN_ENDED")
                calls.reportPrevious(null, turn.turnId).shouldRefuse(401, "WRITER_REQUIRED")
                clock.advance(Duration.ofMinutes(5))
                calls.reportPrevious(me, turn.turnId).shouldRefuse(409, "TURN_ENDED")

                calls.turn(other).previousSentence shouldBe TEXT
            }
        }
    }

    private fun NovelCalls.reportTurn(writer: String, turn: TakenTurn): TakenTurn =
        reportPrevious(writer, turn.turnId).let(NovelCalls::turnOf)
}
