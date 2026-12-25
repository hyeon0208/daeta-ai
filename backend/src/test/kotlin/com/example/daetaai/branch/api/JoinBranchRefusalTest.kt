package com.example.daetaai.branch.api

import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.atOnce
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.support.test.BaseControllerTest
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.post

class JoinBranchRefusalTest : BaseControllerTest() {
    init {
        given("Minji가 연 지점에") {
            val calls = BranchCalls(mockMvc)
            val opened = calls.open(nickname = "Minji")
            opened.status shouldBe 201
            val inviteCode = opened.read<String>("$.inviteCode")
            val members = { calls.invitation(inviteCode).read<Int>("$.memberCount") }

            then("눈으로 같은 닉네임은 들어올 수 없다") {
                listOf("Minji", " minji ", "MINJI", "Min ji", "Ｍｉｎｊｉ", "Min\u200Bji", "Minji\u3164",
                    "Minji\uDB40\uDD00", "Minji\u180B", "Minji\u17B4", "Minji\u2065", "Minji\uFFF0", "Minji\uFFA0").forEach {
                    withClue(it) { calls.join(inviteCode, it).shouldRefuse(409, "NICKNAME_TAKEN") }
                }
                members() shouldBe 1
            }

            then("비었거나 길거나 화면을 흐트러뜨리는 이름, 확인하지 않은 나이는 거절한다") {
                listOf("", "   ", "\u3164", "\u200B\u2800", "\uDB40\uDD00", "\u180B", "\u17B4", "\u0301", "\uD800", "가나다라마바사아자차카", "줄\n바꿈", "뒤\u202E집기").forEach {
                    withClue(it) { calls.join(inviteCode, it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                listOf(false, null).forEach {
                    withClue("나이 확인 $it") {
                        calls.join(inviteCode, "준호", ageConfirmed = it).shouldRefuse(400, "INVALID_REQUEST")
                        calls.open(ageConfirmed = it).shouldRefuse(400, "INVALID_REQUEST")
                    }
                }
                listOf("", "\u3164", "가".repeat(21), "줄\n바꿈").forEach {
                    withClue(it) { calls.open(branchName = it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                listOf(
                    "", "{", "{}", "[]", """{"nickname":null,"ageConfirmed":true}""",
                    """{"nickname":"준호","ageConfirmed":1}""", """{"nickname":"준호","ageConfirmed":"true"}""",
                ).forEach {
                    withClue(it) { calls.post("${BranchCalls.BRANCHES}/$inviteCode/members", it).shouldRefuse(400, "INVALID_REQUEST") }
                }
                members() shouldBe 1
            }

            then("전화번호, 이메일, 주민등록번호 모양은 글자 수를 넘겨도 개인정보로 거절한다") {
                listOf("01012345678", "010-1234-5678", "010ㅡ1234ㅡ5678", "０１０１２３４５６７８", "02-123-4567", "a@b.kr", "minji@mail.com", "990101-2345678").forEach {
                    withClue(it) {
                        calls.join(inviteCode, it).shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED")
                        calls.open(nickname = it).shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED")
                        calls.open(branchName = "모임 $it").shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED")
                    }
                }
                members() shouldBe 1
            }

            then("JSON 답을 받지 않겠다는 요청은 아무것도 저장하지 않고 거절한다") {
                val answer = mockMvc.post("${BranchCalls.BRANCHES}/$inviteCode/members") {
                    contentType = MediaType.APPLICATION_JSON
                    accept = MediaType.TEXT_PLAIN
                    content = """{"nickname":"준호","ageConfirmed":true}"""
                }.andReturn().response
                answer.shouldRefuse(406, "NOT_ACCEPTABLE")
                members() shouldBe 1
            }

            then("이모지나 기호로 된 이름은 들어올 수 있다") {
                val party = calls.openWithMembers(1)
                listOf("👨\u200D👩\u200D👧", "❤\uFE0F", "!!", "ㅋㅋ", "é").forEach {
                    withClue(it) { calls.join(party, it).status shouldBe 201 }
                }
            }

            then("없는 초대 코드로는 들어올 수 없다") {
                calls.join("nowhere", "준호").shouldRefuse(404, "BRANCH_NOT_FOUND")
                calls.invitation("nowhere").shouldRefuse(404, "BRANCH_NOT_FOUND")
            }
        }

        given("날짜나 대표 번호가 든 이름은") {
            val calls = BranchCalls(mockMvc)

            then("막지 않는다") {
                listOf("2026-12-25", "20261225", "1588-1234", "3:2로 이김").forEach {
                    withClue(it) { calls.open(branchName = it, nickname = it).status shouldBe 201 }
                }
            }
        }

        given("다섯 명이 동시에 같은 닉네임을 고르면") {
            val calls = BranchCalls(mockMvc)
            val inviteCode = calls.openWithMembers(1)
            val answers = atOnce(5) { calls.join(inviteCode, "준호") }

            then("한 명만 들어온다") {
                answers.count { it.status == 201 } shouldBe 1
                answers.filter { it.status != 201 }.forEach { it.shouldRefuse(409, "NICKNAME_TAKEN") }
                calls.invitation(inviteCode).read<Int>("$.memberCount") shouldBe 2
            }
        }
    }
}
