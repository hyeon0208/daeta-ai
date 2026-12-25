package com.example.daetaai.support.validation

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class MultiLineTextValidator : ConstraintValidator<MultiLineText, String> {
    private val line = OneLineNameValidator()

    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean =
        line.isValid(value?.replace(lineBreakOrTab, " "), context)

    private companion object {
        val lineBreakOrTab = Regex("[\\r\\n\\t]")
    }
}
