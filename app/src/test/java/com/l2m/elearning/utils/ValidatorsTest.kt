package com.l2m.elearning.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `valid email addresses are accepted`() {
        assertTrue(Validators.isValidEmail("student@example.com"))
        assertTrue(Validators.isValidEmail("john.doe+test@l2m.ai"))
    }

    @Test
    fun `invalid email addresses are rejected`() {
        assertFalse(Validators.isValidEmail(""))
        assertFalse(Validators.isValidEmail("not-an-email"))
        assertFalse(Validators.isValidEmail("missing@domain"))
    }

    @Test
    fun `password must be at least 6 characters`() {
        assertFalse(Validators.isValidPassword("12345"))
        assertTrue(Validators.isValidPassword("123456"))
    }

    @Test
    fun `blank strings are not considered filled`() {
        assertFalse(Validators.isNotBlank("   "))
        assertTrue(Validators.isNotBlank("Android"))
    }

    @Test
    fun `passwords match checks exact equality`() {
        assertTrue(Validators.passwordsMatch("secret123", "secret123"))
        assertFalse(Validators.passwordsMatch("secret123", "secret124"))
    }
}
