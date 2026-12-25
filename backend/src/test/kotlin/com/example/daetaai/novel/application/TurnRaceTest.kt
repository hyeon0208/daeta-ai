package com.example.daetaai.novel.application

import com.example.daetaai.branch.read
import com.example.daetaai.novel.BaseNovelTest
import com.example.daetaai.novel.NovelCalls
import io.kotest.matchers.collections.shouldBeUnique
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class TurnRaceTest : BaseNovelTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("쓸 소설이 여섯 편 있을 때 여섯 명이 동시에 자리를 받으면") {
            then("서로 다른 소설을 받는다") {
                val calls = freshNovels()
                val texts = List(6) { "여섯 편 가운데 ${it}번째 소설이다. 조금 길게 쓴다." }
                val authors = List(6) { calls.writer() }
                // 모두 자리를 잡은 뒤에 써야 소설이 여섯 편으로 갈라진다.
                authors.map { it to calls.turn(it) }.forEachIndexed { i, (author, turn) ->
                    calls.add(author, turn.turnId, texts[i]).status shouldBe 200
                }
                val people = List(6) { calls.writer() }

                val taken = together(people.map { { NovelCalls.turnOf(calls.take(it)) } })

                taken.map { it.turnId }.shouldBeUnique()
                // 자리 응답에는 소설이 무엇인지 없어 저장된 것을 본다. 있던 소설부터 나눠 주는지는 여기서 볼 수 없다.
                // 시험용 H2는 잠긴 줄을 건너뛰기 전에 한 줄로 줄여, 남는 사람에게 새 소설을 준다. PostgreSQL에서 본다(T-010).
                jdbcTemplate.queryForList("SELECT DISTINCT novel_id FROM turn WHERE written_at IS NULL") shouldHaveSize 6
            }
        }

        given("같은 자리로 같은 문장을 여러 번 보내면") {
            then("동시에 와도 하나만 들어가고 모두 같은 성공이다") {
                val calls = freshNovels()
                val (me, next) = calls.writer() to calls.writer()
                val turn = calls.turn(me)

                val sent = together(List(4) { { calls.add(me, turn.turnId, "한 번만 들어간다.") } })

                sent.map { it.status } shouldContainExactly List(4) { 200 }
                sent.map { it.contentAsString }.distinct() shouldHaveSize 1
                calls.turn(next).filledLength shouldBe turn.filledLength + 10
            }

            then("남이 이어 쓴 뒤에 다시 와도 처음과 같은 성공이다") {
                val calls = freshNovels()
                val (me, next) = calls.writer() to calls.writer()
                val turn = calls.turn(me)
                val first = calls.add(me, turn.turnId, "한 번만 들어간다.")
                calls.write(next, "그 뒤를 남이 이었다.")

                val again = calls.add(me, turn.turnId, "한 번만 들어간다.")

                again.status shouldBe 200
                again.contentAsString shouldBe first.contentAsString
            }
        }

        given("같은 사람이 동시에 두 번 자리를 받으면") {
            then("자리는 하나다") {
                val calls = freshNovels()
                val me = calls.writer()

                together(List(2) { { calls.take(me).read<String>("$.turnId") } }).distinct() shouldHaveSize 1
            }
        }
    }

    private fun <T> together(calls: List<() -> T>): List<T> {
        val barrier = CyclicBarrier(calls.size)
        return Executors.newFixedThreadPool(calls.size).use { pool ->
            pool.invokeAll(calls.map { call -> Callable { barrier.await(); call() } }).map { it.get() }
        }
    }
}
