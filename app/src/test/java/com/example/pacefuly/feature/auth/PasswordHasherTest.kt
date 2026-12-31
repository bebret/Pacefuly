package com.example.pacefuly.feature.auth

import com.example.pacefuly.feature.auth.data.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun hashIsDeterministicForSameSalt() {
        val salt = PasswordHasher.newSalt()
        val first = PasswordHasher.hash("rahasia123", salt)
        val second = PasswordHasher.hash("rahasia123", salt)

        assertTrue(first.isNotEmpty())
        assertNotEquals("rahasia123", first)
        assertEquals(first, second)
    }

    @Test
    fun differentSaltsProduceDifferentHashes() {
        val first = PasswordHasher.hash("rahasia123", PasswordHasher.newSalt())
        val second = PasswordHasher.hash("rahasia123", PasswordHasher.newSalt())

        assertNotEquals(first, second)
    }

    @Test
    fun verifyAcceptsCorrectPasswordAndRejectsWrong() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("rahasia123", salt)

        assertTrue(PasswordHasher.verify("rahasia123", salt, hash))
        assertFalse(PasswordHasher.verify("rahasia124", salt, hash))
        assertFalse(PasswordHasher.verify("", salt, hash))
    }

    @Test
    fun newSaltIsRandomHex() {
        val first = PasswordHasher.newSalt()
        val second = PasswordHasher.newSalt()

        assertNotEquals(first, second)
        assertEquals(32, first.length)
        assertTrue(first.all { it in "0123456789abcdef" })
    }
}
