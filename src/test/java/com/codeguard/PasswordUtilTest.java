package com.codeguard;

import com.codeguard.util.PasswordUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    @DisplayName("1. BCrypt password hashing generates valid hash starting with $2a$")
    void testHashPasswordSuccess() {
        String plain = "SecureP@ss123!";
        String hash = PasswordUtil.hashPassword(plain);

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"),
                "Hash should follow BCrypt standard format prefix");
        assertNotEquals(plain, hash, "Hash must never equal plain text");
    }

    @Test
    @DisplayName("2. Password verification returns true for matching password")
    void testPasswordVerificationSuccess() {
        String plain = "AdminSecret2026!";
        String hash = PasswordUtil.hashPassword(plain);

        assertTrue(PasswordUtil.checkPassword(plain, hash));
    }

    @Test
    @DisplayName("3. Invalid password verification returns false for incorrect password")
    void testInvalidPasswordVerification() {
        String plain = "CorrectPassword123";
        String hash = PasswordUtil.hashPassword(plain);

        assertFalse(PasswordUtil.checkPassword("WrongPassword123", hash));
        assertFalse(PasswordUtil.checkPassword("correctpassword123", hash), "Verification must be case-sensitive");
    }

    @Test
    @DisplayName("4. Salting generates distinct hashes for the same plain password")
    void testSaltingGeneratesDifferentHashes() {
        String plain = "SamePasswordEveryTime";
        String hash1 = PasswordUtil.hashPassword(plain);
        String hash2 = PasswordUtil.hashPassword(plain);

        assertNotEquals(hash1, hash2, "Distinct salts must produce distinct hashes");
        assertTrue(PasswordUtil.checkPassword(plain, hash1));
        assertTrue(PasswordUtil.checkPassword(plain, hash2));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("5. Hashing null, empty, or whitespace passwords throws IllegalArgumentException")
    void testHashNullOrEmptyPassword(String invalidPassword) {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(invalidPassword));
    }

    @Test
    @DisplayName("6. Checking with null or empty password or hash safely returns false")
    void testCheckNullOrEmptyInputs() {
        String validHash = PasswordUtil.hashPassword("ValidPass123");

        assertFalse(PasswordUtil.checkPassword(null, validHash));
        assertFalse(PasswordUtil.checkPassword("", validHash));
        assertFalse(PasswordUtil.checkPassword("ValidPass123", null));
        assertFalse(PasswordUtil.checkPassword("ValidPass123", ""));
        assertFalse(PasswordUtil.checkPassword("ValidPass123", "malformed_hash_string"));
    }
}
