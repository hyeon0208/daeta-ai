package com.example.daetaai.support.validation

import com.example.daetaai.support.text.VisibleText
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class OneLineNameValidator : ConstraintValidator<OneLineName, String> {
    override fun isValid(value: String?, context: ConstraintValidatorContext?): Boolean =
        value == null || (!value.contains(unprintable) && VisibleText.of(value).contains(visible))

    private companion object {
        val visible = Regex("[\\p{L}\\p{N}\\p{P}\\p{S}]")
        val unprintable = Regex("[\\p{Cc}\\p{Cs}\\u2028\\u2029\\u202A-\\u202E\\u2066-\\u2069]")
    }
}
