package com.example.daetaai.branch.api

import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.read
import com.example.daetaai.support.test.BaseControllerTest
import io.kotest.matchers.shouldBe

class JoinBranchTest : BaseControllerTest() {
    init {
        given("지점장 혼자 있는 지점의 링크를 받았을 때") {
            val calls = BranchCalls(mockMvc)
            val opened = calls.open(branchName = "수요 모임", nickname = "민지")
            opened.status shouldBe 201
            val inviteCode = opened.read<String>("$.inviteCode")

            `when`("들어오기 전에 초대를 보면") {
                val invitation = calls.invitation(inviteCode)

                then("지점 이름과 인원, 다 찼는지만 보인다") {
                    invitation.status shouldBe 200
                    invitation.read<Map<String, Any>>("$") shouldBe mapOf("branchName" to "수요 모임", "memberCount" to 1, "full" to false)
                }
            }

            `when`("세 사람이 차례로 닉네임을 정하면") {
                val joined = listOf("준호", "서연", "도윤").map { calls.join(inviteCode, it) }

                then("저마다 새 구성원 표를 받는다") {
                    joined.map { it.status } shouldBe listOf(201, 201, 201)
                    joined.map { it.read<String>("$.inviteCode") }.toSet() shouldBe setOf(inviteCode)
                    (joined + opened).map { it.read<String>("$.memberToken") }.toSet().size shouldBe 4
                }

                then("네 번째 사람부터 질문할 수 있고, 들어온 순서대로 보인다") {
                    val branch = calls.branch(inviteCode, "Bearer " + joined.last().read<String>("$.memberToken"))
                    branch.read<String>("$.myMemberId") shouldBe joined.last().read<String>("$.memberId")
                    branch.read<List<String>>("$.members[*].nickname") shouldBe listOf("민지", "준호", "서연", "도윤")
                    branch.read<List<Boolean>>("$.members[*].owner") shouldBe listOf(true, false, false, false)
                    branch.read<Int>("$.membersNeeded") shouldBe 0
                    branch.read<Boolean>("$.canAsk") shouldBe true
                }
            }
        }

        given("세 명인 지점") {
            val calls = BranchCalls(mockMvc)
            val inviteCode = calls.openWithMembers(2)
            val third = calls.join(inviteCode, "서연")

            then("한 명이 더 필요하고 아직 질문할 수 없다") {
                val branch = calls.branch(inviteCode, "Bearer " + third.read<String>("$.memberToken"))
                branch.read<Int>("$.membersNeeded") shouldBe 1
                branch.read<Boolean>("$.canAsk") shouldBe false
            }
        }

        given("닉네임을 따옴표 없는 숫자로 보내면") {
            val calls = BranchCalls(mockMvc)
            val joined = calls.post("${BranchCalls.BRANCHES}/${calls.openWithMembers(1)}/members", """{"nickname":1234,"ageConfirmed":true}""")

            then("글자로 읽어 받아들인다") {
                joined.status shouldBe 201
                calls.branch(joined.read("$.inviteCode"), "Bearer " + joined.read<String>("$.memberToken"))
                    .read<List<String>>("$.members[*].nickname") shouldBe listOf("구성원1", "1234")
            }
        }
    }
}
