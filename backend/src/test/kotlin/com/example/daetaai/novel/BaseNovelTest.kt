package com.example.daetaai.novel

import com.example.daetaai.support.test.BaseControllerTest
import com.example.daetaai.support.test.DatabaseCleaner
import com.example.daetaai.support.test.MovableClock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary

/** 어느 소설을 받는지는 남아 있는 소설 전부에 달려 있어, 시험마다 [freshNovels]로 비우고 시작한다. */
@Import(BaseNovelTest.MovableClockConfiguration::class)
abstract class BaseNovelTest : BaseControllerTest() {
    @Autowired
    protected lateinit var clock: MovableClock

    @Autowired
    private lateinit var databaseCleaner: DatabaseCleaner

    protected fun freshNovels(): NovelCalls {
        databaseCleaner.clean()
        return NovelCalls(mockMvc)
    }

    @TestConfiguration(proxyBeanMethods = false)
    class MovableClockConfiguration {
        @Bean
        @Primary
        fun movableClock(): MovableClock = MovableClock()
    }
}
