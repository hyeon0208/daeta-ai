package com.example.daetaai.support.validation

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/** 줄바꿈과 탭은 되고, 나머지는 [OneLineName]과 같은 조건을 지키는 글. */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [MultiLineTextValidator::class])
annotation class MultiLineText(
    val message: String = "must be visible text",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)
