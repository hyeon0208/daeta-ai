package com.example.daetaai.branch.api

import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.read
import com.example.daetaai.support.test.BaseControllerTest
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldMatch

class OpenBranchTest : BaseControllerTest() {
    init {
        given("단톡방 친구가 지점을 열 때") {
            val calls = BranchCalls(mockMvc)

            `when`("지점 이름과 닉네임을 정하면") {
                val opened = calls.open(branchName = " 수요 모임 ", nickname = " 민지 ")

                then("초대 코드와 구성원 표를 받는다") {
                    opened.status shouldBe 201
                    opened.read<String>("$.inviteCode") shouldMatch "[A-Za-z0-9]{22}"
                    opened.read<String>("$.memberToken").length shouldBe 43
                }

                then("그 표로 보면 나 혼자 있고 내가 지점장이다") {
                    val branch = calls.branch(opened.read("$.inviteCode"), "Bearer " + opened.read<String>("$.memberToken"))
                    branch.status shouldBe 200
                    branch.read<Map<String, Any>>("$") shouldBe mapOf(
                        "branchName" to "수요 모임",
                        "myMemberId" to opened.read<String>("$.memberId"),
                        "members" to listOf(
                            mapOf("memberId" to opened.read<String>("$.memberId"), "nickname" to "민지", "owner" to true, "score" to 0),
                        ),
                        "membersNeeded" to 3,
                        "canAsk" to false,
                        "questions" to emptyList<Any>(),
                    )
                }
            }

            `when`("같은 이름으로 한 번 더 열면") {
                val first = calls.open()
                val second = calls.open()

                then("서로 다른 지점이다") {
                    second.status shouldBe 201
                    second.read<String>("$.inviteCode") shouldNotBe first.read<String>("$.inviteCode")
                    second.read<String>("$.memberToken") shouldNotBe first.read<String>("$.memberToken")
                }
            }
        }
    }
}
