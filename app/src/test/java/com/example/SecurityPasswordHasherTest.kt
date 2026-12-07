package com.example

import com.example.util.SecurityPasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityPasswordHasherTest {

    @Test
    fun testSaltAndHashVerification() {
        val salt1 = SecurityPasswordHasher.generateSalt()
        val salt2 = SecurityPasswordHasher.generateSalt()

        assertEquals(32, salt1.length)
        assertNotEquals(salt1, salt2)

        val hash = SecurityPasswordHasher.hashPassword("Pregacao2026!", salt1)
        assertEquals(64, hash.length)

        assertTrue(SecurityPasswordHasher.verifyPassword("Pregacao2026!", salt1, hash))
        assertFalse(SecurityPasswordHasher.verifyPassword("SenhaErrada", salt1, hash))
        assertFalse(SecurityPasswordHasher.verifyPassword("Pregacao2026!", salt2, hash))
        assertFalse(SecurityPasswordHasher.verifyPassword("Pregacao2026!", "", hash))
        assertFalse(SecurityPasswordHasher.verifyPassword("Pregacao2026!", salt1, "short"))
    }
}
