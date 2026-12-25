package com.example.daetaai.support.logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.UnsynchronizedAppenderBase
import ch.qos.logback.core.spi.AppenderAttachable
import ch.qos.logback.core.spi.AppenderAttachableImpl

/**
 * 모든 로그가 나가는 한 곳. 라이브러리의 문장과 모든 오류 문장을 뺀다.
 * 그 문장에는 보낸 값이나 초대 코드가 든 주소가 있고, 어느 로거가 적을지 미리 다 알 수 없다.
 */
class MessageOmittingAppender private constructor(
    private val outputs: AppenderAttachableImpl<ILoggingEvent>,
) : UnsynchronizedAppenderBase<ILoggingEvent>(), AppenderAttachable<ILoggingEvent> by outputs {
    constructor() : this(AppenderAttachableImpl())

    override fun append(event: ILoggingEvent) {
        outputs.appendLoopOnAppenders(if (mayHoldSentText(event)) MessageOmittedEvent(event) else event)
    }

    // 요청은 main 스레드에서 돌지 않는다. 서버가 뜨지 못한 까닭은 문장까지 있어야 고칠 수 있다.
    // DEBUG는 개발할 때 SQL 같은 문장을 보려고 일부러 켜는 것이라 그대로 둔다.
    private fun mayHoldSentText(event: ILoggingEvent): Boolean =
        event.level.isGreaterOrEqual(Level.INFO) && event.threadName != STARTUP_THREAD

    private companion object {
        const val STARTUP_THREAD = "main"
    }
}
