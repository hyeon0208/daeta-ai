package com.example.daetaai.support.config

import java.time.Clock
import java.time.Duration
import java.time.ZoneId
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class TimeConfiguration {
    @Bean
    fun clock(): Clock =
        // PostgreSQL은 마이크로초까지만 저장한다. 더 잘게 읽으면 방금 준 시각과 다시 읽은 시각이 다르다.
        Clock.tick(Clock.system(ZoneId.of("Asia/Seoul")), Duration.ofNanos(1_000))
}
