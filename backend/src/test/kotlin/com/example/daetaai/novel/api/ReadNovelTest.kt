package com.example.daetaai.novel.api

import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.novel.names
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.time.Duration
import java.util.UUID
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class ReadNovelTest : BaseNovelTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("완성된 소설이 있을 때") {
            then("표 없이 처음부터 끝까지 읽고, 준비한 첫 문장을 밝히고, 지은이로 세지 않는다") {
                val calls = freshNovels()
                val novelId = calls.finish(last = "그렇게 모두 잠들었다.")
                val people = countWriters()

                val novel = NovelCalls.treeOf(calls.novel(novelId))

                novel.names() shouldBe setOf("title", "writerCount", "sentences")
                novel["writerCount"].asInt() shouldBe 2
                novel["sentences"].map { it["prepared"].asBoolean() } shouldBe List(novel["sentences"].size()) { it == 0 }
                novel["sentences"].last()["text"].asText() shouldBe "그렇게 모두 잠들었다."
                novel["sentences"].none { it["mine"].asBoolean() } shouldBe true
                calls.novels().status shouldBe 200
                countWriters() shouldBe people
            }

            then("제목은 첫 문장의 앞 20자이고 넘치면 줄인다") {
                val calls = freshNovels()
                val novel = NovelCalls.treeOf(calls.novel(calls.finish()))
                val first = novel["sentences"].first()["text"].asText()

                novel["title"].asText() shouldBe if (first.length > 20) first.take(20).trimEnd() + "…" else first
            }

            then("내 문장 표시는 나에게만 온다") {
                val calls = freshNovels()
                val writers = calls.writer() to calls.writer()
                val novelId = calls.finish(writers)
                val stranger = calls.writer()
                fun mine(writer: String?) = NovelCalls.treeOf(calls.novel(novelId, writer))["sentences"].map { it["mine"].asBoolean() }

                val (first, second) = mine(writers.first) to mine(writers.second)
                first.zip(second).drop(1).all { (a, b) -> a != b } shouldBe true
                (first.first() || second.first()) shouldBe false
                mine(stranger).any { it } shouldBe false
                mine("unknown").any { it } shouldBe false
            }

            then("목록은 새로 완성된 순서로 20편씩 끊어 준다") {
                val calls = freshNovels()
                val ids = List(21) {
                    clock.advance(Duration.ofSeconds(1))
                    calls.finish()
                }.reversed()

                val first = calls.novels()
                first.read<List<String>>("$.novels[*].novelId") shouldContainExactly ids.take(20)
                first.read<Boolean>("$.hasNext") shouldBe true
                NovelCalls.treeOf(first)["novels"].first().names() shouldBe setOf("novelId", "title", "writerCount")

                val second = calls.novels(before = ids[19])
                second.read<List<String>>("$.novels[*].novelId") shouldContainExactly ids.drop(20)
                second.read<Boolean>("$.hasNext") shouldBe false
            }
        }

        given("없는 소설이면") {
            then("없다고 한다") {
                val calls = freshNovels()

                calls.novel(UUID.randomUUID().toString()).shouldRefuse(404, "NOVEL_NOT_FOUND")
                calls.novel("not-an-id").shouldRefuse(400, "INVALID_REQUEST")
                calls.novels(before = UUID.randomUUID().toString()).shouldRefuse(404, "NOVEL_NOT_FOUND")
            }
        }
    }

    private fun countWriters(): Long =
        jdbcTemplate.queryForObject("SELECT COUNT(*) FROM writer", Long::class.java)!!
}
