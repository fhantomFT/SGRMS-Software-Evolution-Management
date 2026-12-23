package com.example.grademanager

import com.example.grademanager.utils.HashedPassword
import com.example.grademanager.utils.PasswordHasher
import org.junit.Assert.*
import org.junit.Test

class PasswordHasherTest {

    @Test fun acceptsCorrectPasswordAndRejectsWrongOne() {
        val stored = PasswordHasher.hash("correct horse")
        assertTrue(PasswordHasher.verify("correct horse", stored))
        assertFalse(PasswordHasher.verify("Correct horse", stored))
        assertFalse(PasswordHasher.verify("", stored))
    }

    @Test fun samePasswordGetsDifferentSaltAndHash() {
        val first = PasswordHasher.hash("same-password")
        val second = PasswordHasher.hash("same-password")
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
    }

    @Test fun matchesPublishedPbkdf2Vector() {
        // RFC 7914 section 11: password "passwd", salt "salt", 1 iteration.
        val stored = HashedPassword(
            hash = "55ac046e56e3089fec1691c22544b605f94185216dde0465e68b9d57c20dacbc",
            salt = "73616c74",
            iterations = 1,
            algorithm = "PBKDF2WithHmacSHA256"
        )
        assertTrue(PasswordHasher.verify("passwd", stored))
    }

    @Test fun verifiesHashesMadeByTheOlderAndroidFallback() {
        // RFC 6070 key for "password"/"salt", 1 iteration, extended to 32 bytes.
        val stored = HashedPassword(
            hash = "0c60c80f961f0e71f3a9b524af6012062fe037a6e0f0eb94fe8fc46bdc637164",
            salt = "73616c74",
            iterations = 1,
            algorithm = "PBKDF2WithHmacSHA1"
        )
        assertTrue(PasswordHasher.verify("password", stored))
    }
}
