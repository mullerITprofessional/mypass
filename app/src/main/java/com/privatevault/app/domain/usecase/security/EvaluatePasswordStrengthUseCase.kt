package com.privatevault.app.domain.usecase.security

import com.privatevault.app.domain.model.PasswordStrength

class EvaluatePasswordStrengthUseCase {
    operator fun invoke(password: String): PasswordStrength {
        return PasswordStrength.evaluate(password)
    }
}
