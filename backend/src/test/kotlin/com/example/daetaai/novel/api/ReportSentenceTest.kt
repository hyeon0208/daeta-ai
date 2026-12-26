package com.example.daetaai.novel.api

import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.novel.names
import com.fasterxml.jackson.databind.JsonNode
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.util.UUID
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class ReportSentenceTest : BaseNovelTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("완성작의 문장을 신고하면") {
            then("표가 없어도 되고, 그 문장만 모두에게 가려진다") {
                val calls = freshNovels()
                val novelId = calls.finish(last = "불쾌한 마지막 문장이다.")
                val before = calls.read(novelId)
                val last = before["sentences"].size() - 1

                val answer = calls.report(novelId, last)

                answer.status shouldBe 200
                NovelCalls.treeOf(answer)["state"].asText() shouldBe "REPORTED"
                calls.novel(novelId).getContentAsString(Charsets.UTF_8) shouldNotContain "불쾌한"
                val after = calls.read(novelId)
                after["sentences"][last]["state"].asText() shouldBe "REPORTED"
                after["sentences"][last]["text"].isNull shouldBe true
                after["title"] shouldBe before["title"]
                after["writerCount"] shouldBe before["writerCount"]
                after["sentences"].toList().dropLast(1) shouldBe before["sentences"].toList().dropLast(1)
            }

            then("다시 신고해도 같은 성공이다") {
                val calls = freshNovels()
                val novelId = calls.finish()

                val answers = List(2) { calls.report(novelId, 1) }

                answers.map { it.status } shouldBe listOf(200, 200)
                answers.map { NovelCalls.treeOf(it)["state"].asText() } shouldBe listOf("REPORTED", "REPORTED")
            }
        }

        given("운영자가 되살린 문장과 준비한 첫 문장은") {
            then("신고해도 가려지지 않는다") {
                val calls = freshNovels()
                val novelId = calls.finish()
                calls.report(novelId, 1).status shouldBe 200
                jdbcTemplate.update("UPDATE sentence SET review_state = 'KEPT' WHERE position = 1")
                val before = calls.read(novelId)

                listOf(0, 1).forEach { NovelCalls.treeOf(calls.report(novelId, it))["state"].asText() shouldBe "SHOWN" }

                calls.read(novelId) shouldBe before
                before["sentences"].filter { it["text"].isNull } shouldHaveSize 0
            }
        }

        given("신고할 수 없는 것이면") {
            then("쓰는 중인 소설의 내용은 알리지 않고 거절한다") {
                val calls = freshNovels()
                calls.write(calls.writer(), "아직 쓰는 중인 문장이다.")
                val novelId = jdbcTemplate.queryForObject("SELECT id FROM novel", UUID::class.java).toString()

                listOf(1, 99).forEach {
                    val answer = calls.report(novelId, it)
                    answer.shouldRefuse(409, "NOVEL_NOT_FINISHED")
                    NovelCalls.treeOf(answer).names() shouldBe setOf("code", "message", "traceId")
                }
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sentence WHERE review_state = 'REPORTED'", Int::class.java) shouldBe 0
            }

            then("없는 문장과 없는 소설은 없다고 한다") {
                val calls = freshNovels()

                calls.report(calls.finish(), 99).shouldRefuse(404, "SENTENCE_NOT_FOUND")
                calls.report(UUID.randomUUID().toString(), 1).shouldRefuse(404, "NOVEL_NOT_FOUND")
            }
        }
    }

    private fun NovelCalls.read(novelId: String): JsonNode =
        NovelCalls.treeOf(novel(novelId))
}
