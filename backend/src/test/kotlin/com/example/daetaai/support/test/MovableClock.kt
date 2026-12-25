package com.example.daetaai.support.test

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** 시험이 옮기는 시계. 제한 시간과 공개 시각의 경계를 기다리지 않고 본다. */
class MovableClock : Clock() {
    @Volatile
    private var now: Instant = Instant.parse("2026-12-25T03:00:00Z")

    fun advance(duration: Duration) {
        now += duration
    }

    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this
}
