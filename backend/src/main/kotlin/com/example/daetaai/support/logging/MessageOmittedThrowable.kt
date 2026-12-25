package com.example.daetaai.support.logging

import ch.qos.logback.classic.spi.IThrowableProxy
import ch.qos.logback.classic.spi.ThrowableProxy
import java.sql.SQLException

/** 문장을 뺀 오류. 종류, 코드 위치, SQL 상태 코드만 남긴다. */
internal class MessageOmittedThrowable(private val original: IThrowableProxy) : IThrowableProxy by original {
    override fun getMessage(): String =
        ((original as? ThrowableProxy)?.throwable as? SQLException)?.let { "SQLState=${it.sqlState}" }
            ?: MessageOmittedEvent.OMITTED

    // toString()을 바꾼 오류의 문장이 여기로 온다.
    override fun getOverridingMessage(): String? = null

    override fun getCause(): IThrowableProxy? = original.cause?.let(::MessageOmittedThrowable)

    override fun getSuppressed(): Array<IThrowableProxy> =
        original.suppressed.orEmpty().map(::MessageOmittedThrowable).toTypedArray()
}
