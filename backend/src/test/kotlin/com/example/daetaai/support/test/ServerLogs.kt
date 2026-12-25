package com.example.daetaai.support.test

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.classic.spi.ThrowableProxyUtil
import ch.qos.logback.core.read.ListAppender
import com.example.daetaai.support.logging.MessageOmittingAppender
import io.kotest.matchers.types.shouldBeInstanceOf
import org.slf4j.LoggerFactory

/** 서버가 실제로 내보내는 로그. root에는 문장을 빼는 출력 하나만 있어야 하고, 그 뒤에서 모은다. */
object ServerLogs {
    fun during(run: () -> Unit): List<ILoggingEvent> {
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
}

fun ILoggingEvent.fullText(): String =
    listOfNotNull(level, loggerName, formattedMessage, mdcPropertyMap, keyValuePairs, throwableProxy?.let(ThrowableProxyUtil::asString))
        .joinToString(" ")
