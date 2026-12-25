package com.example.daetaai.branch.api

import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.branch.text
import com.example.daetaai.support.test.BaseControllerTest
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class BranchAccessTest : BaseControllerTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("지점 두 곳이 있을 때") {
            val calls = BranchCalls(mockMvc)
            val mine = calls.open(branchName = "우리 지점", nickname = "민지")
            val other = calls.open(branchName = "옆 지점", nickname = "준호")
            listOf(mine.status, other.status) shouldBe listOf(201, 201)
            val inviteCode = mine.read<String>("$.inviteCode")
            val myToken = mine.read<String>("$.memberToken")

            then("이 지점의 표가 없으면 아무것도 볼 수 없다") {
                val refused = mapOf(
                    "표 없음" to null,
                    "빈 표" to "Bearer ",
                    "틀린 표" to "Bearer " + myToken.reversed(),
                    "다른 방식" to "Basic $myToken",
                    "다른 지점의 표" to "Bearer " + other.read<String>("$.memberToken"),
                )
                refused.forEach { (name, authorization) ->
                    withClue(name) {
                        val answer = calls.branch(inviteCode, authorization)
                        answer.shouldRefuse(401, "MEMBER_REQUIRED")
                        answer.text() shouldNotContain "우리 지점"
                        answer.text() shouldNotContain "민지"
                    }
                }
            }

            then("없는 지점은 없다고 답한다") {
                calls.branch("nowhere", "Bearer $myToken").shouldRefuse(404, "BRANCH_NOT_FOUND")
            }

            then("데이터베이스에는 표의 원래 값이 없다") {
                val rows = jdbcTemplate.queryForList("SELECT * FROM branch_member") + jdbcTemplate.queryForList("SELECT * FROM branch")
                rows.shouldNotBeEmpty()
                rows.joinToString() shouldNotContain myToken
            }
        }
    }
}
