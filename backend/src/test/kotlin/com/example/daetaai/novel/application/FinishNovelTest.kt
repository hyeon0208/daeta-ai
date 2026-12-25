package com.example.daetaai.novel.application

import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class FinishNovelTest : BaseNovelTest() {
    init {
        given("소설이 차 갈 때") {
            then("319자면 마지막이 아니고 320자면 마지막 문장 차례다") {
                listOf(319 to false, 320 to true).forEach { (length, last) ->
                    val calls = freshNovels()
                    calls.fillTo(length, calls.writer() to calls.writer())
                    val turn = calls.turn(calls.writer())

                    turn.filledLength shouldBe length
                    turn.lastTurn shouldBe last
                }
            }

            then("마지막 문장에 30자가 남게 그 앞 문장을 줄인다") {
                val calls = freshNovels()
                calls.fillTo(319, calls.writer() to calls.writer())
                val (me, closer) = calls.writer() to calls.writer()
                val turn = calls.turn(me)

                calls.add(me, turn.turnId, "가".repeat(52)).shouldRefuse(400, "INVALID_REQUEST")
                calls.add(me, turn.turnId, "가".repeat(51)).status shouldBe 200

                val last = calls.turn(closer)
                last.filledLength shouldBe 370
                last.lastTurn shouldBe true
                calls.add(closer, last.turnId, "끝".repeat(31)).shouldRefuse(400, "INVALID_REQUEST")
                calls.add(closer, last.turnId, "끝".repeat(30)).read<Int>("$.filledLength") shouldBe 400
            }
        }

        given("마지막 문장을 넣으면") {
            then("완성되고, 지은이 수가 적히고, 더는 자리를 주지 않는다") {
                val calls = freshNovels()
                val writers = calls.writer() to calls.writer()
                calls.fillTo(320, writers)
                val closer = calls.writer()
                val turn = calls.turn(closer)

                val novelId = calls.add(closer, turn.turnId, "끝".repeat(80)).read<String>("$.finishedNovelId")

                calls.novel(novelId).read<Int>("$.writerCount") shouldBe 3
                calls.novel(novelId).let(NovelCalls::treeOf)["sentences"].sumOf { it["text"].asText().length } shouldBe 400
                calls.turn(calls.writer()).previousSentence shouldNotBe "끝".repeat(80)
            }

            then("마지막이 아닌 문장에는 완성된 소설이 없다") {
                val calls = freshNovels()

                NovelCalls.treeOf(calls.write(calls.writer(), "아직 끝이 아니다."))["finishedNovelId"].isNull shouldBe true
            }
        }
    }
}
