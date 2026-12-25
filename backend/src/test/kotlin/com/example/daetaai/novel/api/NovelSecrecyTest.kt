package com.example.daetaai.novel.api

import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import com.example.daetaai.novel.names
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class NovelSecrecyTest : BaseNovelTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("아직 쓰는 중인 소설이 있을 때") {
            then("자리 응답에는 정해 둔 다섯 가지만 있고 앞의 앞 문장은 없다") {
                val calls = freshNovels()
                calls.write(calls.writer(), "이 문장은 숨어야 한다.")
                calls.write(calls.writer(), "이 문장만 보인다.")
                val reader = calls.writer()

                listOf(calls.take(reader), calls.current(reader)).forEach {
                    NovelCalls.treeOf(it).names() shouldBe setOf("turnId", "previousSentence", "filledLength", "endsAt", "lastTurn")
                    it.getContentAsString(Charsets.UTF_8) shouldNotContain "숨어야"
                }
            }

            then("쓰고 난 응답에도 찬 정도뿐이다") {
                val calls = freshNovels()
                val response = NovelCalls.treeOf(calls.write(calls.writer(), "아직 끝이 아니다."))

                response.names() shouldBe setOf("filledLength", "finishedNovelId")
                response["finishedNovelId"].isNull shouldBe true
            }

            then("id를 알아내 읽어도 내용, 제목, 길이 없이 거절한다") {
                val calls = freshNovels()
                val me = calls.writer()
                calls.write(me, "이 문장은 숨어야 한다.")
                val novelId = jdbcTemplate.queryForObject("SELECT id FROM novel", java.util.UUID::class.java).toString()

                listOf(calls.novel(novelId), calls.novel(novelId, me)).forEach {
                    it.shouldRefuse(409, "NOVEL_NOT_FINISHED")
                    NovelCalls.treeOf(it).names() shouldBe setOf("code", "message", "traceId")
                }
            }

            then("목록에는 없고, 책장에는 내 문장과 찬 정도만 있다") {
                val calls = freshNovels()
                val (me, other) = calls.writer() to calls.writer()
                calls.write(me, "내가 쓴 문장이다.")
                calls.write(other, "남이 이어 쓴 문장이다.")

                calls.novels().read<List<Any>>("$.novels") shouldHaveSize 0
                val writing = NovelCalls.treeOf(calls.shelf(me))["writing"].single()
                writing.names() shouldBe setOf("mySentences", "filledLength")
                writing["mySentences"].map { it.asText() } shouldBe listOf("내가 쓴 문장이다.")
            }
        }
    }
}
