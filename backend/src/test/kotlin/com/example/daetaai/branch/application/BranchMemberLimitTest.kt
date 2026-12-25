package com.example.daetaai.branch.application

import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.atOnce
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.support.test.BaseControllerTest
import io.kotest.matchers.shouldBe

class BranchMemberLimitTest : BaseControllerTest() {
    init {
        given("19명인 지점에") {
            val calls = BranchCalls(mockMvc)
            val inviteCode = calls.openWithMembers(19)

            `when`("다섯 명이 동시에 들어오면") {
                val answers = atOnce(5) { calls.join(inviteCode, "늦은사람$it") }

                then("한 명만 들어오고 넷은 다 찼다는 답을 받는다") {
                    answers.count { it.status == 201 } shouldBe 1
                    answers.filter { it.status != 201 }.forEach { it.shouldRefuse(409, "BRANCH_FULL") }
                }

                then("인원은 20이고 다 찼다고 보인다") {
                    val invitation = calls.invitation(inviteCode)
                    invitation.read<Int>("$.memberCount") shouldBe 20
                    invitation.read<Boolean>("$.full") shouldBe true
                }

                then("이미 있는 닉네임이어도 다 찼다고 답한다") {
                    calls.join(inviteCode, "구성원1").shouldRefuse(409, "BRANCH_FULL")
                }
            }
        }
    }
}
