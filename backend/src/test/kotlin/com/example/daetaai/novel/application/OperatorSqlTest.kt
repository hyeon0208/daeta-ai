package com.example.daetaai.novel.application

import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import com.fasterxml.jackson.databind.JsonNode
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.support.TransactionTemplate

private const val BAD = "운영자가 지울 나쁜 문장이다. 길게 써서 앞선다."

/** 운영자가 붙여 넣는 명령을 docs/topics/deployment.md에서 그대로 꺼내 돌린다. 표가 바뀌면 문서가 틀린 것을 안다. */
class OperatorSqlTest : BaseNovelTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    init {
        given("완성작의 문장이 신고됐을 때") {
            then("목록에 그 문장만 나오고, 되살리면 다시 읽히며 또 신고해도 가려지지 않는다") {
                val calls = freshNovels()
                val novelId = calls.finish(last = BAD)
                val before = calls.sentences(novelId)
                calls.report(novelId, before.size - 1).status shouldBe 200

                val listed = jdbcTemplate.queryForList(commandOf("신고 목록").single())
                listed.map { it["text"] } shouldBe listOf(BAD)
                listed.single()["novel_id"].toString() shouldBe novelId
                run("되살리기", idOf(BAD))

                calls.sentences(novelId) shouldBe before
                calls.report(novelId, before.size - 1).status shouldBe 200
                calls.sentences(novelId) shouldBe before
            }

            then("한꺼번에 되돌리면 다시 신고할 수 있다") {
                val calls = freshNovels()
                val novelId = calls.finish()
                val before = calls.sentences(novelId)
                listOf(1, 2).forEach { calls.report(novelId, it).status shouldBe 200 }

                run("한꺼번에 되돌리기")

                calls.sentences(novelId) shouldBe before
                calls.report(novelId, 1).status shouldBe 200
                calls.sentences(novelId)[1]["state"].asText() shouldBe "REPORTED"
            }

            then("문장을 지우면 글은 사라지고 지운 자리만 남으며, 늦은 신고가 되돌리지 않는다") {
                val calls = freshNovels()
                val novelId = calls.finish(last = BAD)
                val last = calls.sentences(novelId).size - 1
                calls.report(novelId, last)

                run("문장 지우기", idOf(BAD))
                calls.report(novelId, last).status shouldBe 200

                calls.sentences(novelId)[last]["state"].asText() shouldBe "REMOVED"
                count("text = '$BAD'") shouldBe 0
                count("review_state = 'REPORTED'") shouldBe 0
            }
        }

        given("쓰는 중인 소설의 문장을 지우면") {
            then("지우지 않은 앞 문장부터 이어지고, 그 문장을 쓴 사람은 바로 뒤에 쓰지 못한다") {
                val calls = freshNovels()
                val (one, two, me) = List(3) { calls.writer() }
                val kept = "앞에 남을 문장이다. 이것도 길게 써서 앞선다."
                calls.write(one, kept)
                calls.write(two, BAD)
                calls.reportPrevious(me, calls.turn(me).turnId).status shouldBe 200

                run("문장 지우기", idOf(BAD))
                clock.advance(Duration.ofMinutes(5))

                calls.turn(one).previousSentence shouldNotBe kept
                val turn = calls.turn(two)
                turn.previousSentence shouldBe kept
                calls.add(two, turn.turnId, "지운 뒤에 이어 쓴 문장이다.").status shouldBe 200
            }
        }

        given("그 문장을 보고 이어 쓰던 사람이 있을 때 문장을 지우면") {
            then("자리가 끝나, 늦은 신고가 보지 않은 앞 문장을 가리지 않는다") {
                val calls = freshNovels()
                val (one, two, me, next) = List(4) { calls.writer() }
                val kept = "앞에 남을 문장이다. 이것도 길게 써서 앞선다."
                calls.write(one, kept)
                calls.write(two, BAD)
                val turn = calls.turn(me)
                turn.previousSentence shouldBe BAD

                run("문장 지우기", idOf(BAD))

                calls.reportPrevious(me, turn.turnId).shouldRefuse(409, "TURN_ENDED")
                count("review_state = 'REPORTED'") shouldBe 0
                calls.turn(next).previousSentence shouldBe kept
            }

            then("남은 앞 문장을 쓴 사람이 자기 문장 바로 뒤에 쓰지 못한다") {
                val calls = freshNovels()
                val (one, two) = calls.writer() to calls.writer()
                calls.write(one, "앞에 남을 문장이다. 이것도 길게 써서 앞선다.")
                calls.write(two, BAD)
                val turn = calls.turn(one)
                turn.previousSentence shouldBe BAD

                run("문장 지우기", idOf(BAD))

                calls.add(one, turn.turnId, "내 문장 바로 뒤에 쓴 문장이다.").shouldRefuse(409, "TURN_ENDED")
            }
        }

        given("소설을 지우면") {
            then("목록, 읽기, 내 책장에서 사라진다") {
                val calls = freshNovels()
                val writers = calls.writer() to calls.writer()
                val novelId = calls.finish(writers)

                run("소설 지우기", novelId)

                calls.novel(novelId).shouldRefuse(404, "NOVEL_NOT_FOUND")
                calls.novels().read<List<Any>>("$.novels") shouldHaveSize 0
                calls.shelf(writers.first).read<List<Any>>("$.finished") shouldHaveSize 0
            }

            then("쓰던 사람은 자리가 끝났다고 안내받고 새 자리를 받는다") {
                val calls = freshNovels()
                val (one, me) = calls.writer() to calls.writer()
                calls.write(one, BAD)
                val turn = calls.turn(me)
                val novelId = jdbcTemplate.queryForObject("SELECT novel_id FROM sentence WHERE text = ?", java.util.UUID::class.java, BAD)

                run("소설 지우기", novelId.toString())

                calls.add(me, turn.turnId, "사라진 소설에 쓴 문장이다.").shouldRefuse(409, "TURN_ENDED")
                calls.turn(me).previousSentence shouldNotBe BAD
            }
        }

        given("앞 버전으로 되돌리기 전에") {
            then("신고된 글이 데이터베이스에 남지 않는다") {
                val calls = freshNovels()
                val novelId = calls.finish(last = BAD)
                calls.report(novelId, calls.sentences(novelId).size - 1)

                run("앞 버전으로 되돌리기 전")

                count("text = '$BAD'") shouldBe 0
                count("review_state = 'REPORTED'") shouldBe 0
            }

            then("다시 새 버전이 되면 멈췄던 소설이 이어지고, 남은 앞 문장을 쓴 사람은 받지 않는다") {
                val calls = freshNovels()
                val (one, two, me) = List(3) { calls.writer() }
                val kept = "앞에 남을 문장이다. 이것도 길게 써서 앞선다."
                calls.write(one, kept)
                calls.write(two, BAD)
                calls.reportPrevious(me, calls.turn(me).turnId).status shouldBe 200

                run("앞 버전으로 되돌리기 전")
                clock.advance(Duration.ofMinutes(5))

                calls.turn(one).previousSentence shouldNotBe kept
                calls.turn(two).previousSentence shouldBe kept
            }
        }
    }

    private fun NovelCalls.sentences(novelId: String): List<JsonNode> =
        NovelCalls.treeOf(novel(novelId))["sentences"].toList()

    private fun idOf(text: String): String =
        jdbcTemplate.queryForObject("SELECT id FROM sentence WHERE text = ?", java.util.UUID::class.java, text).toString()

    private fun count(condition: String): Int? =
        jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sentence WHERE $condition", Int::class.java)

    private fun run(name: String, id: String? = null) {
        transactionTemplate.executeWithoutResult { commandOf(name, id).forEach(jdbcTemplate::execute) }
    }

    /** 트랜잭션은 시험이 연다. */
    private fun commandOf(name: String, id: String? = null): List<String> {
        val block = checkNotNull(Regex("-- ${Regex.escape(name)}\n(.*?)(?=\n-- |\n```)", RegexOption.DOT_MATCHES_ALL).find(DOCUMENT)) {
            "The document has no command called $name."
        }.groupValues[1]
        val filled = if (id == null) block else block.replace(Regex("'(문장|소설)의 id'"), "'$id'")

        return filled.split(";").map { it.trim() }.filter { it.isNotEmpty() && it !in setOf("BEGIN", "COMMIT") }
    }

    private companion object {
        val DOCUMENT: String = Files.readString(Path.of("../docs/topics/deployment.md"))
    }
}
