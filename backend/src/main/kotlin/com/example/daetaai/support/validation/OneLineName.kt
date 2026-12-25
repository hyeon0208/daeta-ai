package com.example.daetaai.support.validation

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

/** 글자, 숫자, 기호가 하나는 있고, 줄이나 글 방향을 바꾸는 글자와 깨진 글자가 없는 이름. */
@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [OneLineNameValidator::class])
annotation class OneLineName(
    val message: String = "must be a visible name on one line",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)
