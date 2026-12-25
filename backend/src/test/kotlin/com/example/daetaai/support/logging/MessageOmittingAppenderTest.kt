package com.example.daetaai.support.logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.classic.spi.LoggingEvent
import ch.qos.logback.classic.spi.ThrowableProxyUtil
import ch.qos.logback.core.read.ListAppender
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.sql.SQLException

class MessageOmittingAppenderTest : BehaviorSpec() {
    init {
        given("요청을 처리하는 스레드의 로그") {
            then("라이브러리의 문장과 인자는 빼고 로거 이름과 수준은 남긴다") {
                val written = write(LIBRARY, "http-exec-1")

                written.formattedMessage shouldBe "(message omitted)"
                written.message shouldBe "(message omitted)"
                written.argumentArray shouldBe null
                written.loggerName shouldBe LIBRARY
                written.level shouldBe Level.WARN
            }

            then("우리 코드의 문장은 남긴다") {
                write(OURS, "http-exec-1").formattedMessage shouldBe "path secret"
            }

            then("우리 코드가 남긴 오류라도 원인, 함께 난 오류, 바꾼 toString의 문장까지 빼고 종류와 위치, SQL 상태를 남긴다") {
                val failure = IllegalStateException("secret", SQLException("secret", "23505", CustomTextException()))
                failure.addSuppressed(IllegalArgumentException("secret"))

                val text = ThrowableProxyUtil.asString(write(OURS, "http-exec-1", failure).throwableProxy)

                text shouldNotContain "secret"
                listOf(
                    "IllegalStateException",
                    "SQLException: SQLState=23505",
                    "CustomTextException",
                    "IllegalArgumentException",
                    "at ${MessageOmittingAppenderTest::class.java.name}",
                ).forEach { text shouldContain it }
            }
        }

        given("서버를 띄우는 스레드의 로그") {
            then("뜨지 못한 까닭을 알 수 있게 그대로 둔다") {
                val written = write(LIBRARY, "main", IllegalStateException("port in use"))

                written.formattedMessage shouldBe "path secret"
                written.throwableProxy.message shouldBe "port in use"
            }
        }
    }

    private fun write(loggerName: String, thread: String, failure: Throwable? = null): ILoggingEvent {
        val written = ListAppender<ILoggingEvent>().apply { start() }
        val event = LoggingEvent("", LoggerContext().getLogger(loggerName), Level.WARN, "path {}", failure, arrayOf("secret"))
        event.threadName = thread
        MessageOmittingAppender().apply {
            addAppender(written)
            start()
        }.doAppend(event)
        return written.list.single()
    }

    private class CustomTextException : RuntimeException() {
        override fun toString(): String = "secret"
    }

    private companion object {
        const val LIBRARY = "org.springframework.web.servlet.resource.ResourceHandlerUtils"
        const val OURS = "com.example.daetaai.support.error.GlobalExceptionHandler"
    }
}
