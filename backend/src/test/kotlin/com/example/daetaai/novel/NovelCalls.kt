package com.example.daetaai.novel

import com.example.daetaai.branch.read
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import io.kotest.matchers.shouldBe
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request

/** 화면 서버가 부르는 그대로 소설 API를 부른다. 사람은 표로만 가리킨다. */
class NovelCalls(
    private val mockMvc: MockMvc,
) {
    fun writer(): String {
        val response = call(null, HttpMethod.POST, "writers")
        response.status shouldBe 201
        return response.read("$.writerToken")
    }

    fun take(writer: String?): MockHttpServletResponse =
        call(writer, HttpMethod.POST, "turns")

    fun current(writer: String?): MockHttpServletResponse =
        call(writer, HttpMethod.GET, "turns/current")

    fun skip(writer: String?, turnId: String): MockHttpServletResponse =
        call(writer, HttpMethod.POST, "turns/$turnId/skip")

    fun add(writer: String?, turnId: String, text: String?): MockHttpServletResponse =
        call(writer, HttpMethod.POST, "turns/$turnId/sentence", mapOf("text" to text))

    fun reportPrevious(writer: String?, turnId: String): MockHttpServletResponse =
        call(writer, HttpMethod.POST, "turns/$turnId/report")

    fun report(novelId: String, position: Int): MockHttpServletResponse =
        call(null, HttpMethod.POST, "novels/$novelId/sentences/$position/report")

    fun novels(before: String? = null): MockHttpServletResponse =
        call(null, HttpMethod.GET, "novels" + (before?.let { "?before=$it" } ?: ""))

    fun novel(novelId: String, writer: String? = null): MockHttpServletResponse =
        call(writer, HttpMethod.GET, "novels/$novelId")

    fun shelf(writer: String?): MockHttpServletResponse =
        call(writer, HttpMethod.GET, "shelf")

    /** 자리를 받아 바로 쓴다. */
    fun write(writer: String, text: String): MockHttpServletResponse {
        val turn = turn(writer)
        return add(writer, turn.turnId, text).also { it.status shouldBe 200 }
    }

    fun turn(writer: String): TakenTurn =
        turnOf(take(writer))

    /** 두 사람이 번갈아 써서 가장 많이 찬 소설을 딱 [length]자로 만든다. 앞에 쓴 사람은 [writers]의 두 번째다. */
    fun fillTo(length: Int, writers: Pair<String, String>) {
        var (next, other) = writers
        while (true) {
            val turn = turn(next)
            val left = length - turn.filledLength
            // 남은 길이가 5자보다 작게 쪼개지지 않게 40자씩 쓰고, 끝에서 맞춘다.
            val size = if (left <= 50) left else 40
            add(next, turn.turnId, "가".repeat(size)).status shouldBe 200
            if (size == left) return
            next = other.also { other = next }
        }
    }

    /** 소설 하나를 완성하고 id를 돌려준다. 마지막 문장은 [last]다. */
    fun finish(writers: Pair<String, String> = writer() to writer(), last: String = "그렇게 끝났다."): String {
        fillTo(320, writers)
        val closer = writers.toList().first { take(it).read<Boolean>("$.lastTurn") }
        return write(closer, last).read("$.finishedNovelId")
    }

    private fun call(writer: String?, method: HttpMethod, path: String, body: Map<String, Any?>? = null): MockHttpServletResponse =
        mockMvc.request(method, "/api/v1/$path") {
            writer?.let { header(HttpHeaders.AUTHORIZATION, "Bearer $it") }
            body?.let {
                contentType = MediaType.APPLICATION_JSON
                content = json.writeValueAsBytes(it)
            }
        }.andReturn().response

    companion object {
        private val json = ObjectMapper()

        fun treeOf(response: MockHttpServletResponse): JsonNode =
            json.readTree(response.contentAsByteArray)

        fun turnOf(response: MockHttpServletResponse): TakenTurn {
            response.status shouldBe 200
            return TakenTurn(
                turnId = response.read("$.turnId"),
                previousSentence = response.read("$.previousSentence"),
                filledLength = response.read("$.filledLength"),
                endsAt = response.read("$.endsAt"),
                lastTurn = response.read("$.lastTurn"),
            )
        }
    }
}

/** 응답에 있는 이름 전부. 새 필드가 몰래 늘면 시험이 안다. */
fun JsonNode.names(): Set<String> =
    fieldNames().asSequence().toSet()
