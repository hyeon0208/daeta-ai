package com.example.daetaai.question.api

import ch.qos.logback.classic.Level
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.question.PlayBranch
import com.example.daetaai.support.test.BaseServerTest
import com.example.daetaai.support.test.ServerLogs
import com.example.daetaai.support.test.fullText
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

class QuestionLogTest : BaseServerTest() {
    init {
        given("운영과 같은 로그 수준에서") {
            `when`("질문부터 정체 공개까지 부르고 거절되는 요청도 섞으면") {
                val branch = PlayBranch(mockMvc, size = 4, nickname = { "secretnk$it" })
                val (asker, substitute) = branch.members
                val (one, two) = branch.others
                lateinit var questionIds: List<String>
                val logs = ServerLogs.during {
                    val asked = branch.ask(asker, text = "비밀질문 secretquestion")
                    asked.status shouldBe 201
                    val first = asked.read<String>("$.questionId")
                    branch.ask(asker, text = "비밀질문 010-1234-5678").shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED")
                    branch.ask(asker, text = "비밀질문").shouldRefuse(409, "OPEN_QUESTION_EXISTS")
                    branch.question(asker, "secretid").shouldRefuse(400, "INVALID_REQUEST")
                    branch.claim(substitute, first).status shouldBe 200
                    branch.claim(one, first).shouldRefuse(409, "SEAT_TAKEN")
                    branch.answer(one, first, "비밀답변 secretanswer").shouldRefuse(409, "SEAT_LOST")
                    branch.answer(substitute, first, "비밀답변 secretanswer").status shouldBe 200
                    branch.guess(asker, first, one.id).status shouldBe 200
                    branch.guess(asker, first, one.id).shouldRefuse(409, "ALREADY_GUESSED")
                    branch.guess(one, first, two.id).status shouldBe 200
                    branch.guess(two, first, substitute.id).read<String>("$.status") shouldBe "REVEALED"

                    val second = branch.answered()
                    branch.reveal(one, second).shouldRefuse(403, "ASKER_ONLY")
                    branch.reveal(asker, second).status shouldBe 200
                    branch.reveal(asker, second).status shouldBe 200
                    questionIds = listOf(first, second)
                }
                val text = logs.joinToString("\n") { it.fullText() }

                then("질문, 답, 공개가 질문마다 한 번씩, 거절은 코드로 남는다") {
                    listOf("question_asked", "question_answered", "question_revealed").forEach { event ->
                        questionIds.forEach { id -> withClue("$event $id") { Regex("event=$event .*$id").findAll(text).count() shouldBe 1 } }
                    }
                    listOf("PERSONAL_INFO_NOT_ALLOWED", "SEAT_TAKEN", "ALREADY_GUESSED", "ASKER_ONLY").forEach { text shouldContain it }
                    logs.filter { it.level.isGreaterOrEqual(Level.WARN) }.map { it.fullText() }.shouldBeEmpty()
                }

                then("보낸 글, 닉네임, 구성원 표와 id, 초대 코드는 남지 않는다") {
                    val secrets = listOf("비밀", "secret", "010-1234", branch.inviteCode) + branch.members.flatMap { listOf(it.nickname, it.token, it.id) }
                    logs.forEach { event ->
                        secrets.forEach { secret -> withClue(event.loggerName) { event.fullText() shouldNotContain secret } }
                    }
                }
            }
        }
    }
}
