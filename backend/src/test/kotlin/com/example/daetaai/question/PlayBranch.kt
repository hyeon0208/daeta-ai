package com.example.daetaai.question

import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.read
import com.example.daetaai.support.test.MovableClock
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import io.kotest.matchers.shouldBe
import java.time.Duration
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request

/** 구성원이 모인 지점 하나. 화면 서버가 부르는 그대로 질문 API를 부른다. */
class PlayBranch(
    private val mockMvc: MockMvc,
    size: Int,
    private val clock: MovableClock? = null,
    nickname: (Int) -> String = { "구성원$it" },
) {
    private val calls = BranchCalls(mockMvc)
    val inviteCode: String
    private val joined = mutableListOf<PlayMember>()
    val members: List<PlayMember> get() = joined

    // 시험에서 늘 같은 사람이 맡는 몫. 나머지는 [others]다.
    val asker get() = joined[0]
    val substitute get() = joined[1]
    val others get() = joined.drop(2)

    init {
        val opened = calls.open(nickname = nickname(1))
        opened.status shouldBe 201
        inviteCode = opened.read("$.inviteCode")
        joined += memberOf(opened, nickname(1))
        (2..size).forEach { join(nickname(it)) }
    }

    /** 앞사람보다 1초 늦게 들어온다. */
    fun join(nickname: String): PlayMember {
        clock?.advance(Duration.ofSeconds(1))
        val response = calls.join(inviteCode, nickname)
        response.status shouldBe 201
        return memberOf(response, nickname).also { joined += it }
    }

    fun branch(member: PlayMember): MockHttpServletResponse =
        calls.branch(inviteCode, "Bearer ${member.token}")

    fun ask(
        member: PlayMember?,
        text: String? = "주말에 뭐 하면 좋을까?",
        department: Any? = "MOM_NAGGING",
        revealDelay: String? = null,
    ): MockHttpServletResponse =
        call(member, HttpMethod.POST, "questions", mapOf("text" to text, "department" to department, "revealDelay" to revealDelay))

    fun question(member: PlayMember?, questionId: String): MockHttpServletResponse =
        call(member, HttpMethod.GET, "questions/$questionId")

    fun claim(member: PlayMember?, questionId: String): MockHttpServletResponse =
        call(member, HttpMethod.POST, "questions/$questionId/substitute")

    fun answer(member: PlayMember?, questionId: String, text: String? = "이불부터 개. 밥은 먹었니?"): MockHttpServletResponse =
        call(member, HttpMethod.POST, "questions/$questionId/answer", mapOf("text" to text))

    fun guess(member: PlayMember?, questionId: String, pickedId: String?): MockHttpServletResponse =
        call(member, HttpMethod.POST, "questions/$questionId/guess", mapOf("memberId" to pickedId))

    fun reveal(member: PlayMember?, questionId: String): MockHttpServletResponse =
        call(member, HttpMethod.POST, "questions/$questionId/reveal")

    /** 질문 하나를 올리고 id를 돌려준다. */
    fun asked(revealDelay: String? = null): String {
        val response = ask(asker, revealDelay = revealDelay)
        response.status shouldBe 201
        return response.read("$.questionId")
    }

    /** 질문하고 대타가 답까지 낸 질문의 id. */
    fun answered(revealDelay: String? = null): String {
        val questionId = asked(revealDelay)
        claim(substitute, questionId).status shouldBe 200
        answer(substitute, questionId).status shouldBe 200
        return questionId
    }

    fun status(questionId: String, member: PlayMember = asker): String =
        question(member, questionId).read("$.status")

    private fun call(member: PlayMember?, method: HttpMethod, path: String, body: Map<String, Any?>? = null): MockHttpServletResponse =
        mockMvc.request(method, "${BranchCalls.BRANCHES}/$inviteCode/$path") {
            member?.let { header(HttpHeaders.AUTHORIZATION, "Bearer ${it.token}") }
            body?.let {
                contentType = MediaType.APPLICATION_JSON
                content = json.writeValueAsBytes(it.filterValues { value -> value != null })
            }
        }.andReturn().response

    private fun memberOf(response: MockHttpServletResponse, nickname: String): PlayMember =
        PlayMember(id = response.read("$.memberId"), nickname = nickname, token = response.read("$.memberToken"))

    companion object {
        private val json = ObjectMapper()

        fun treeOf(response: MockHttpServletResponse): JsonNode =
            json.readTree(response.contentAsByteArray)
    }
}

/** 이름이 [names]인 필드를 뺀 응답 전체. 두 사람의 응답이 같은지 볼 때 쓴다. */
fun MockHttpServletResponse.without(vararg names: String): JsonNode =
    PlayBranch.treeOf(this).apply { names.forEach { (this as ObjectNode).remove(it) } }

/** 부를 때마다 다른 traceId를 뺀 거절. */
fun MockHttpServletResponse.refusal(): Pair<Int, JsonNode> =
    status to without("traceId")
