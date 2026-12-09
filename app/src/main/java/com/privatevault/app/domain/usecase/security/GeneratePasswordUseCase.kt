package com.privatevault.app.domain.usecase.security

import java.security.SecureRandom

class GeneratePasswordUseCase {

    companion object {
        const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
        const val NUMBERS = "0123456789"
        const val SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?"
        const val AMBIGUOUS = "1lI0O"
    }

    private val secureRandom = SecureRandom()

    operator fun invoke(
        length: Int = 16,
        includeUppercase: Boolean = true,
        includeLowercase: Boolean = true,
        includeNumbers: Boolean = true,
        includeSymbols: Boolean = true,
        excludeAmbiguous: Boolean = false
    ): String {
        require(length in 4..64) { "Password length must be between 4 and 64" }

        var upper = UPPERCASE
        var lower = LOWERCASE
        var nums = NUMBERS
        var syms = SYMBOLS

        if (excludeAmbiguous) {
            upper = upper.filter { it !in AMBIGUOUS }
            lower = lower.filter { it !in AMBIGUOUS }
            nums = nums.filter { it !in AMBIGUOUS }
            syms = syms.filter { it !in AMBIGUOUS }
        }

        val charPool = StringBuilder()
        val guaranteedChars = mutableListOf<Char>()

        if (includeUppercase && upper.isNotEmpty()) {
            charPool.append(upper)
            guaranteedChars.add(upper[secureRandom.nextInt(upper.length)])
        }
        if (includeLowercase && lower.isNotEmpty()) {
            charPool.append(lower)
            guaranteedChars.add(lower[secureRandom.nextInt(lower.length)])
        }
        if (includeNumbers && nums.isNotEmpty()) {
            charPool.append(nums)
            guaranteedChars.add(nums[secureRandom.nextInt(nums.length)])
        }
        if (includeSymbols && syms.isNotEmpty()) {
            charPool.append(syms)
            guaranteedChars.add(syms[secureRandom.nextInt(syms.length)])
        }

        if (charPool.isEmpty()) {
            // Fallback to lowercase + numbers if nothing was selected
            charPool.append(LOWERCASE).append(NUMBERS)
            guaranteedChars.add(LOWERCASE[secureRandom.nextInt(LOWERCASE.length)])
        }

        val pool = charPool.toString()
        val passwordChars = mutableListOf<Char>()
        passwordChars.addAll(guaranteedChars)

        while (passwordChars.size < length) {
            val randomIndex = secureRandom.nextInt(pool.length)
            passwordChars.add(pool[randomIndex])
        }

        // Cryptographically shuffle
        for (i in passwordChars.indices.reversed()) {
            val j = secureRandom.nextInt(i + 1)
            val temp = passwordChars[i]
            passwordChars[i] = passwordChars[j]
            passwordChars[j] = temp
        }

        return passwordChars.joinToString("")
    }
}
