package com.example.daetaai.support.logging

import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.classic.spi.IThrowableProxy
import java.time.Instant
import org.slf4j.Marker
import org.slf4j.event.KeyValuePair

/** 우리 코드의 문장만 그대로 두고, 오류는 종류와 위치만 남긴 로그. */
internal class MessageOmittedEvent(private val original: ILoggingEvent) : ILoggingEvent by original {
    private val ours = original.loggerName.startsWith(OUR_PACKAGE)

    override fun getMessage(): String? = if (ours) original.message else OMITTED

    override fun getFormattedMessage(): String? = if (ours) original.formattedMessage else OMITTED

    override fun getArgumentArray(): Array<Any?>? = if (ours) original.argumentArray else null

    override fun getKeyValuePairs(): List<KeyValuePair>? = if (ours) original.keyValuePairs else null

    override fun getThrowableProxy(): IThrowableProxy? = original.throwableProxy?.let(::MessageOmittedThrowable)

    // Kotlin의 by는 Java의 default 메서드를 넘겨주지 않는다.
    override fun getInstant(): Instant? = original.instant

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun getMarker(): Marker? = original.marker

    companion object {
        const val OMITTED = "(message omitted)"
        private const val OUR_PACKAGE = "com.example.daetaai."
    }
}
