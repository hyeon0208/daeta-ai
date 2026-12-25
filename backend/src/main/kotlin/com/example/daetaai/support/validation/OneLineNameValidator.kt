package com.example.daetaai.support.validation

import com.example.daetaai.support.text.VisibleText
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class OneLineNameValidator : ConstraintValidator<OneLineName, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean =
        value == null || (!value.contains(layoutBreaking) && VisibleText.withoutWhitespace(value).isNotEmpty())

    private companion object {
        val layoutBreaking = Regex("[\\p{Cc}\\u2028\\u2029\\u202A-\\u202E\\u2066-\\u2069]")
    }
}
