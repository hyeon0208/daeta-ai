package com.example.daetaai.branch.api

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.classic.spi.ThrowableProxyUtil
import ch.qos.logback.core.read.ListAppender
import com.example.daetaai.branch.BranchCalls
import com.example.daetaai.branch.read
import com.example.daetaai.branch.shouldRefuse
import com.example.daetaai.support.logging.MessageOmittingAppender
import com.example.daetaai.support.test.BaseServerTest
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.put

class BranchLogTest : BaseServerTest() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    init {
        given("운영과 같은 로그 수준에서") {
            val calls = BranchCalls(mockMvc)

            `when`("지점을 열고, 들어오고, 거절되고, 예상 못 한 실패까지 일어나면") {
                lateinit var secrets: List<String>
                val logs = logsOf {
                    val opened = calls.open(branchName = "비밀모임", nickname = "비밀지점장")
                    opened.status shouldBe 201
                    val inviteCode = opened.read<String>("$.inviteCode")
                    val joined = calls.join(inviteCode, "비밀친구")
                    calls.join(inviteCode, "비밀친구").shouldRefuse(409, "NICKNAME_TAKEN")
                    calls.join(inviteCode, "비밀010-1234-5678").shouldRefuse(400, "PERSONAL_INFO_NOT_ALLOWED")
                    calls.post("${BranchCalls.BRANCHES}/$inviteCode/members", """{"nickname":"비밀친구2","ageConfirmed":"비밀"}""")
                        .shouldRefuse(400, "INVALID_REQUEST")
                    calls.branch(inviteCode, "Bearer 비밀표").shouldRefuse(401, "MEMBER_REQUIRED")
                    failInDatabase { calls.post(BranchCalls.BRANCHES, it).status } shouldBe listOf(201, 500)
                    secrets = listOf("비밀", DUPLICATE, "010-1234", inviteCode) + listOf(opened, joined).map { it.read<String>("$.memberToken") }
                }

                then("일어난 일과 거절 코드, 예상 못 한 실패가 남는다") {
                    val text = logs.joinToString("\n") { it.fullText() }
                    listOf("branch_opened", "branch_joined", "NICKNAME_TAKEN", "MEMBER_REQUIRED").forEach { text shouldContain it }
                    logs.filter { it.level == Level.ERROR }.shouldNotBeEmpty()
                }

                then("닉네임, 지점 이름, 구성원 표, 초대 코드는 남지 않는다") {
                    logs.forEach { event ->
                        secrets.forEach { secret -> withClue(event.loggerName) { event.fullText() shouldNotContain secret } }
                    }
                }
            }

            `when`("초대 코드가 든 없는 주소나 틀린 방식으로 부르면") {
                val inviteCode = calls.openWithMembers(1)
                val logs = logsOf {
                    mockMvc.put("${BranchCalls.BRANCHES}/$inviteCode").andReturn().response.status shouldBe 405
                    calls.post("${BranchCalls.BRANCHES}/$inviteCode/nowhere", "{}").status shouldBe 404
                }

                then("오류로 남기지 않고 초대 코드도 남지 않는다") {
                    logs.filter { it.level == Level.ERROR }.shouldBeEmpty()
                    logs.forEach { it.fullText() shouldNotContain inviteCode }
                }
            }

            `when`("Spring이 문장에 주소나 오류를 적는 요청을 보내면") {
                val inviteCode = calls.openWithMembers(1)
                val branch = "${BranchCalls.BRANCHES}/$inviteCode"
                lateinit var statuses: List<String>
                val logs = logsOf {
                    statuses = listOf("WEB-INF/web.xml", "META-INF", "../x/y", "%2e%2e/x/y").map { sendRaw("$branch/$it") }
                    send("POST", "$branch/members", "application/json", DUPLICATE, "multipart/form-data").statusCode() shouldBe 415
                }

                then("404나 400으로 답한다") {
                    statuses.forEach { it.split(" ")[1] shouldBeIn listOf("400", "404") }
                }

                then("오류로 남기지 않고 보낸 값과 초대 코드도 남지 않는다") {
                    logs.filter { it.level == Level.ERROR }.map { it.fullText() }.shouldBeEmpty()
                    logs.forEach { event ->
                        listOf(DUPLICATE, inviteCode).forEach { secret ->
                            withClue(event.loggerName) { event.fullText() shouldNotContain secret }
                        }
                    }
                }
            }

            listOf("application/json", "text/plain", "text/html").forEach { accept ->
                `when`("실제 포트에서 $accept 응답을 달라며 거절되고 실패하는 요청을 보내면") {
                    val inviteCode = calls.openWithMembers(1)
                    val members = "${BranchCalls.BRANCHES}/$inviteCode/members"
                    val logs = logsOf {
                        send("POST", members, accept, """{"nickname":"010-1234-5678","ageConfirmed":true}""").statusCode() shouldBeIn listOf(400, 406)
                        send("POST", members, accept, """{"nickname":"$DUPLICATE","ageConfirmed":"$DUPLICATE"}""").statusCode() shouldBeIn listOf(400, 406)
                        send("GET", "${BranchCalls.BRANCHES}/$inviteCode/nowhere/$DUPLICATE", accept).statusCode() shouldBe 404
                        send("PUT", members, accept, "{}").statusCode() shouldBe 405
                        sendRaw("${BranchCalls.BRANCHES}/$inviteCode/{x}") shouldContain "400"
                    }
                    lateinit var failureStatuses: List<Int>
                    val failure = logsOf {
                        failureStatuses = failInDatabase { send("POST", BranchCalls.BRANCHES, accept, it).statusCode() }
                    }

                    then("JSON을 받는 요청만 데이터베이스까지 간다") {
                        failureStatuses shouldBe if (accept == "application/json") listOf(201, 500) else listOf(406, 406)
                    }

                    then("거절은 오류로 남기지 않는다") {
                        logs.filter { it.level.isGreaterOrEqual(Level.WARN) }.map { it.fullText() }.shouldBeEmpty()
                    }

                    then("보낸 값과 초대 코드는 남지 않는다") {
                        (logs + failure).forEach { event ->
                            listOf(DUPLICATE, "010-1234", inviteCode).forEach { secret ->
                                withClue(event.loggerName) { event.fullText() shouldNotContain secret }
                            }
                        }
                    }
                }
            }
        }
    }

    /** 닉네임이 온 데이터에서 하나여야 한다는 조건을 잠깐 걸어, 닉네임이 든 데이터베이스 오류를 낸다. */
    private fun failInDatabase(open: (String) -> Int): List<Int> {
        jdbcTemplate.execute("DELETE FROM branch_member")
        jdbcTemplate.execute("CREATE UNIQUE INDEX only_one_nickname ON branch_member (nickname)")
        try {
            return List(2) { open("""{"branchName":"모임","nickname":"$DUPLICATE","ageConfirmed":true}""") }
        } finally {
            jdbcTemplate.execute("DROP INDEX only_one_nickname")
        }
    }

    /** 서버가 실제로 내보내는 로그. root에는 문장을 빼는 출력 하나만 있어야 하고, 그 뒤에서 모은다. */
    private fun logsOf(run: () -> Unit): List<ILoggingEvent> {
        val root = logger(org.slf4j.Logger.ROOT_LOGGER_NAME)
        val output = root.iteratorForAppenders().asSequence().toList().single().shouldBeInstanceOf<MessageOmittingAppender>()
        // 테스트 설정만 SQL과 그 값을 찍는다. 운영에는 없는 로그라 그동안 끈다.
        val sqlLoggers = listOf("org.hibernate.SQL", "org.hibernate.orm.jdbc.bind").map { logger(it) to logger(it).level }
        val appender = ListAppender<ILoggingEvent>().apply { start() }
        sqlLoggers.forEach { (sqlLogger, _) -> sqlLogger.level = null }
        output.addAppender(appender)
        try {
            run()
        } finally {
            output.detachAppender(appender)
            sqlLoggers.forEach { (sqlLogger, level) -> sqlLogger.level = level }
        }
        return appender.list.toList()
    }

    private fun logger(name: String): Logger =
        LoggerFactory.getLogger(name) as Logger

    private fun ILoggingEvent.fullText(): String =
        listOfNotNull(level, loggerName, formattedMessage, mdcPropertyMap, keyValuePairs, throwableProxy?.let(ThrowableProxyUtil::asString))
            .joinToString(" ")

    private companion object {
        // H2는 오류 문장의 한글을 코드 값으로 바꿔 적어서, 새는지 보려면 영문이어야 한다.
        const val DUPLICATE = "secretdup"
    }
}
