package com.example.daetaai.support.validation

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/** 전화번호, 이메일, 주민등록번호 모양이 든 글을 거절한다. 다른 조건도 함께 어기면 이 거절이 먼저다(GlobalExceptionHandler). */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [NoPersonalInfoValidator::class])
annotation class NoPersonalInfo(
    val message: String = "must not contain personal information",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)
