package com.example.daetaai.branch

import com.jayway.jsonpath.JsonPath
import io.kotest.matchers.shouldBe
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

/** 화면 서버가 부르는 그대로 지점 API를 부른다. */
class BranchCalls(
    private val mockMvc: MockMvc,
) {
    fun open(branchName: String = "수요 모임", nickname: String = "민지", ageConfirmed: Boolean? = true): MockHttpServletResponse =
        post(BRANCHES, body("branchName" to branchName, "nickname" to nickname, "ageConfirmed" to ageConfirmed))

    fun join(inviteCode: String, nickname: String, ageConfirmed: Boolean? = true): MockHttpServletResponse =
        post("$BRANCHES/$inviteCode/members", body("nickname" to nickname, "ageConfirmed" to ageConfirmed))

    fun invitation(inviteCode: String): MockHttpServletResponse =
        mockMvc.get("$BRANCHES/$inviteCode/invitation").andReturn().response

    fun branch(inviteCode: String, authorization: String?): MockHttpServletResponse =
        mockMvc.get("$BRANCHES/$inviteCode") {
            authorization?.let { header(HttpHeaders.AUTHORIZATION, it) }
        }.andReturn().response

    fun post(url: String, json: String): MockHttpServletResponse =
        mockMvc.post(url) {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andReturn().response

    /** 지점을 열고 [size]명이 될 때까지 들어온다. 초대 코드를 돌려준다. */
    fun openWithMembers(size: Int): String {
        val opened = open(nickname = "구성원1")
        opened.status shouldBe 201
        val inviteCode = opened.read<String>("$.inviteCode")
        (2..size).forEach { join(inviteCode, "구성원$it").status shouldBe 201 }
        return inviteCode
    }

    private fun body(vararg fields: Pair<String, Any?>): String =
        fields.filter { it.second != null }.joinToString(",", "{", "}") { (name, value) ->
            "\"$name\":" + if (value is String) "\"${escape(value)}\"" else "$value"
        }

    private fun escape(value: String): String =
        value.map { if (it.isISOControl() || it.isSurrogate() || it.code in 0x2000..0x206F) "\\u%04x".format(it.code) else "$it" }.joinToString("")

    companion object {
        const val BRANCHES = "/api/v1/branches"
    }
}

fun MockHttpServletResponse.text(): String = getContentAsString(Charsets.UTF_8)

fun <T> MockHttpServletResponse.read(path: String): T = JsonPath.read(text(), path)

/** 상태와 거절 코드를 함께 본다. */
fun MockHttpServletResponse.shouldRefuse(status: Int, code: String) {
    (this.status to read<String>("$.code")) shouldBe (status to code)
}

/** [count]명이 같은 순간에 부른다. */
fun <T> atOnce(count: Int, call: (Int) -> T): List<T> {
    val barrier = CyclicBarrier(count)
    return Executors.newFixedThreadPool(count).use { pool ->
        (1..count)
            .map { n ->
                pool.submit<T> {
                    barrier.await(10, TimeUnit.SECONDS)
                    call(n)
                }
            }
            .map { it.get(30, TimeUnit.SECONDS) }
    }
}
