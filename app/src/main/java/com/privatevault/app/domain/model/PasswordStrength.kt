package com.privatevault.app.domain.model

enum class PasswordStrength(
    val score: Int,
    val label: String,
    val colorHex: Long
) {
    VERY_WEAK(0, "Very Weak", 0xFFE53935),
    WEAK(1, "Weak", 0xFFFB8C00),
    FAIR(2, "Fair", 0xFFFDD835),
    STRONG(3, "Strong", 0xFF43A047),
    VERY_STRONG(4, "Very Strong", 0xFF00E5FF);

    companion object {
        fun evaluate(password: String): PasswordStrength {
            if (password.isEmpty()) return VERY_WEAK
            var score = 0
            if (password.length >= 8) score++
            if (password.length >= 12) score++
            if (password.length >= 16) score++
            if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
            if (password.any { it.isDigit() }) score++
            if (password.any { !it.isLetterOrDigit() }) score++

            return when {
                score <= 1 -> VERY_WEAK
                score == 2 -> WEAK
                score in 3..4 -> FAIR
                score == 5 -> STRONG
                else -> VERY_STRONG
            }
        }
    }
}
