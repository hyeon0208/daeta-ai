package com.example.daetaai.question

import com.example.daetaai.support.test.BaseControllerTest
import com.example.daetaai.support.test.MovableClock
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary

/** 시각을 옮겨 가며 한 판을 부른다. 데이터베이스를 지우지 않으므로 시험마다 새 지점을 연다. */
@Import(BaseQuestionTest.MovableClockConfiguration::class)
abstract class BaseQuestionTest : BaseControllerTest() {
    @Autowired
    protected lateinit var clock: MovableClock

    protected fun branchOf(size: Int): PlayBranch =
        PlayBranch(mockMvc, size, clock)

    @TestConfiguration(proxyBeanMethods = false)
    class MovableClockConfiguration {
        @Bean
        @Primary
        fun movableClock(): MovableClock = MovableClock()
    }
}
