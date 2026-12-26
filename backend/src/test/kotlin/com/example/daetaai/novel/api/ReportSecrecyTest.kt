package com.example.daetaai.novel.api

import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.support.test.BaseServerTest
import com.example.daetaai.support.test.DatabaseCleaner
import com.example.daetaai.support.test.ServerLogs
import com.example.daetaai.support.test.fullText
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class ReportSecrecyTest : BaseServerTest() {
    @Autowired
    private lateinit var databaseCleaner: DatabaseCleaner

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("완성작의 문장과 쓰는 중인 소설의 문장을 신고했을 때") {
            then("쓴 사람에게도, 어떤 응답과 로그에도 그 글이 없다") {
                databaseCleaner.clean()
                val calls = NovelCalls(mockMvc)
                val writers = calls.writer() to calls.writer()
                val (reporter, stranger) = calls.writer() to calls.writer()
                val novelId = calls.finish(writers, last = "마지막 secretending")
                val last = NovelCalls.treeOf(calls.novel(novelId))["sentences"].size() - 1
                calls.write(writers.first, "쓰는 중 secretwriting")
                val turn = calls.turn(reporter)
                turn.previousSentence shouldBe "쓰는 중 secretwriting"

                val logs = ServerLogs.during {
                    val answers = listOf(
                        calls.report(novelId, last),
                        calls.reportPrevious(reporter, turn.turnId),
                        calls.current(reporter),
                        calls.take(stranger),
                        calls.novel(novelId),
                        calls.novel(novelId, writers.first),
                        calls.novel(novelId, writers.second),
                        calls.shelf(writers.first),
                        calls.shelf(writers.second),
                    )
                    answers.forEach {
                        it.status shouldBe 200
                        it.getContentAsString(Charsets.UTF_8) shouldNotContain "secret"
                    }
                }.map { it.fullText() }

                NovelCalls.treeOf(calls.shelf(writers.first))["writing"].single()["mySentences"].map { it.asText() } shouldBe
                    listOf("(확인 중인 문장)")
                val hidden = listOf("secret", reporter, turn.turnId) +
                    jdbcTemplate.queryForList("SELECT CAST(id AS VARCHAR) FROM writer", String::class.java).map { it!! }
                logs.filter { line -> hidden.any { it in line } }.shouldBeEmpty()
                logs.joinToString("\n") shouldContain "event=sentence_reported novelId=$novelId"
            }
        }
    }
}
