package com.example.daetaai.support.settings

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import org.springframework.boot.env.YamlPropertySourceLoader
import org.springframework.core.env.MapPropertySource
import org.springframework.core.env.StandardEnvironment
import org.springframework.core.io.ClassPathResource

class VercelSettingsTest : BehaviorSpec() {
    init {
        given("Neon이 넣어 주는 값") {
            then("모아 쓰는 주소가 아닌 직접 붙는 주소로 암호화해 붙는다") {
                val settings = settings(NEON)

                settings.getRequiredProperty("spring.datasource.url") shouldBe
                    "jdbc:postgresql://direct.neon.test/novels?sslmode=require"
                settings.getRequiredProperty("spring.datasource.username") shouldBe "writer"
                settings.getRequiredProperty("spring.datasource.password") shouldBe "secret"
                settings.getRequiredProperty("spring.datasource.hikari.maximum-pool-size") shouldBe "5"
            }
        }

        given("Vercel에 뜨는 서버") {
            then("80번에서 듣고 API 문서 화면을 끈다") {
                val settings = settings(NEON)

                settings.getRequiredProperty("server.port") shouldBe "80"
                settings.getRequiredProperty("springdoc.api-docs.enabled") shouldBe "false"
                settings.getRequiredProperty("springdoc.swagger-ui.enabled") shouldBe "false"
            }
        }

        given("빠진 값") {
            NEON.keys.forEach { missing ->
                then("${missing}이 없으면 다른 곳에 붙지 않고 실패한다") {
                    val settings = settings(NEON - missing)

                    shouldThrow<IllegalArgumentException> {
                        DATASOURCE.forEach { settings.getRequiredProperty("spring.datasource.$it") }
                    }
                }
            }
        }
    }

    /** 이 컴퓨터의 환경 변수는 빼고, 주어진 값과 vercel 설정만 읽는다. */
    private fun settings(given: Map<String, String>) = StandardEnvironment().apply {
        propertySources.toList().forEach { propertySources.remove(it.name) }
        propertySources.addLast(MapPropertySource("given", given))
        YamlPropertySourceLoader().load("vercel", ClassPathResource("application-vercel.yml")).forEach(propertySources::addLast)
    }

    private companion object {
        val NEON = mapOf(
            "PGHOST_UNPOOLED" to "direct.neon.test",
            "PGDATABASE" to "novels",
            "PGUSER" to "writer",
            "PGPASSWORD" to "secret",
        )
        val DATASOURCE = listOf("url", "username", "password")
    }
}
