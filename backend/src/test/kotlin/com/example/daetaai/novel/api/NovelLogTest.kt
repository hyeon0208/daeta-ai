package com.example.daetaai.novel.api

import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.support.test.BaseServerTest
import com.example.daetaai.support.test.DatabaseCleaner
import com.example.daetaai.support.test.ServerLogs
import com.example.daetaai.support.test.fullText
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class NovelLogTest : BaseServerTest() {
    @Autowired
    private lateinit var databaseCleaner: DatabaseCleaner

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("운영과 같은 로그 수준에서") {
            then("자리부터 완성까지와 거절을 부르면 일 이름과 소설 id만 남는다") {
                databaseCleaner.clean()
                val calls = NovelCalls(mockMvc)
                lateinit var novelId: String
                lateinit var secrets: List<String>
                val logs = ServerLogs.during {
                    val writers = calls.writer() to calls.writer()
                    val turn = calls.turn(writers.first)
                    calls.add(writers.first, turn.turnId, "비밀문장 secretsentence").status shouldBe 200
                    calls.add(writers.second, turn.turnId, "거절문장 secretrefusal").shouldRefuse(409, "TURN_ENDED")
                    calls.take("secret-unknown-token").shouldRefuse(401, "WRITER_REQUIRED")
                    novelId = calls.finish(writers.second to writers.first, last = "마지막 secretending")
                    calls.novel(novelId, writers.first).status shouldBe 200
                    calls.shelf(writers.first).status shouldBe 200
                    secrets = listOf(writers.first, writers.second, turn.turnId, turn.previousSentence, "secret", "비밀문장", "가가가가가") +
                        jdbcTemplate.queryForList("SELECT CAST(id AS VARCHAR) FROM writer", String::class.java).map { it!! }
                }.map { it.fullText() }

                logs.filter { line -> secrets.any { it in line } }.shouldBeEmpty()
                val all = logs.joinToString("\n")
                listOf("event=turn_taken", "event=sentence_added", "event=novel_finished").forEach { all shouldContain "$it novelId=$novelId" }
                all shouldContain "event=refused code=TURN_ENDED"
            }
        }
    }
}
