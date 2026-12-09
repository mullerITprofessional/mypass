package com.privatevault.app

import com.privatevault.app.domain.model.PasswordStrength
import com.privatevault.app.domain.usecase.security.EvaluatePasswordStrengthUseCase
import com.privatevault.app.domain.usecase.security.GeneratePasswordUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordGeneratorTest {

    private val generator = GeneratePasswordUseCase()
    private val evaluator = EvaluatePasswordStrengthUseCase()

    @Test
    fun testGeneratedPasswordLengths() {
        val lengths = listOf(8, 16, 24, 32, 64)
        for (len in lengths) {
            val pass = generator(length = len)
            assertEquals("Generated password length must match requested length", len, pass.length)
        }
    }

    @Test
    fun testCharacterSetInclusions() {
        // Generate with all sets enabled
        val pass = generator(
            length = 24,
            includeUppercase = true,
            includeLowercase = true,
            includeNumbers = true,
            includeSymbols = true
        )

        assertTrue("Must include uppercase", pass.any { it.isUpperCase() })
        assertTrue("Must include lowercase", pass.any { it.isLowerCase() })
        assertTrue("Must include digits", pass.any { it.isDigit() })
        assertTrue("Must include symbols", pass.any { !it.isLetterOrDigit() })
    }

    @Test
    fun testExcludeAmbiguousCharacters() {
        val ambiguous = "1lI0O"
        val pass = generator(
            length = 40,
            includeUppercase = true,
            includeLowercase = true,
            includeNumbers = true,
            includeSymbols = true,
            excludeAmbiguous = true
        )

        for (ch in ambiguous) {
            assertFalse("Ambiguous character '$ch' must not be in password", pass.contains(ch))
        }
    }

    @Test
    fun testPasswordStrengthEvaluator() {
        assertEquals(PasswordStrength.VERY_WEAK, evaluator(""))
        assertEquals(PasswordStrength.VERY_WEAK, evaluator("abc"))
        assertEquals(PasswordStrength.VERY_WEAK, evaluator("abcdefgh"))
        assertEquals(PasswordStrength.WEAK, evaluator("abcdefgh1"))
        assertTrue(evaluator("Abcd1234!@#$").score >= PasswordStrength.FAIR.score)
        assertTrue(evaluator("SuperSecure_Password_2026!#$").score >= PasswordStrength.STRONG.score)
    }
}
