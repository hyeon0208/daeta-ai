package com.example.daetaai.novel.api

import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.novel.infrastructure.JpaWriterRepository
import com.example.daetaai.novel.names
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.time.Duration
import org.springframework.beans.factory.annotation.Autowired

class ShelfTest : BaseNovelTest() {
    @Autowired
    private lateinit var writerRepository: JpaWriterRepository

    init {
        given("완성된 소설과 쓰는 중인 소설에 참여했을 때") {
            then("둘을 나눠 주고, 완성된 것은 읽을 수 있는 id가 있다") {
                val calls = freshNovels()
                val writers = calls.writer() to calls.writer()
                val novelId = calls.finish(writers)
                calls.write(writers.first, "새 소설에 쓴 문장이다.")

                val shelf = NovelCalls.treeOf(calls.shelf(writers.first))

                shelf.names() shouldBe setOf("finished", "writing")
                shelf["finished"].map { it["novelId"].asText() } shouldContainExactly listOf(novelId)
                shelf["writing"].single()["mySentences"].map { it.asText() } shouldContainExactly listOf("새 소설에 쓴 문장이다.")
            }
        }

        given("남만 쓴 소설이 있을 때") {
            then("내 책장은 비어 있다") {
                val calls = freshNovels()
                calls.finish()
                calls.write(calls.writer(), "남이 쓴 문장이다.")
                val me = calls.writer()
                calls.turn(me)

                calls.shelf(me).read<List<Any>>("$.finished") shouldHaveSize 0
                calls.shelf(me).read<List<Any>>("$.writing") shouldHaveSize 0
            }
        }

        given("책장만 보러 와도") {
            then("마지막 방문이 늘어난다") {
                val calls = freshNovels()
                val me = calls.writer()
                clock.advance(Duration.ofDays(3))

                calls.shelf(me).status shouldBe 200

                writerRepository.findAll().single().lastVisitedAt shouldBe clock.instant()
            }
        }

        given("표가 없으면") {
            then("책장을 주지 않는다") {
                freshNovels().shelf(null).shouldRefuse(401, "WRITER_REQUIRED")
            }
        }
    }
}
