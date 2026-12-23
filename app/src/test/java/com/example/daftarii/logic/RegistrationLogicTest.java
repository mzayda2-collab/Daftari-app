package com.example.daftarii.logic;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** اختبارات أخطاء Firebase وقوة كلمة السر (القصة #2). */
public class RegistrationLogicTest {

    // ---------- AuthError ----------

    @Test
    public void authError_wrongEmailOrPassword_sameMessage() {
        assertEquals(AuthError.WRONG_CREDENTIALS, AuthError.fromFirebaseCode("ERROR_WRONG_PASSWORD"));
        assertEquals(AuthError.WRONG_CREDENTIALS, AuthError.fromFirebaseCode("ERROR_USER_NOT_FOUND"));
        assertEquals(AuthError.WRONG_CREDENTIALS, AuthError.fromFirebaseCode("ERROR_INVALID_CREDENTIAL"));
    }

    @Test
    public void authError_otherCodes() {
        assertEquals(AuthError.INVALID_EMAIL, AuthError.fromFirebaseCode("ERROR_INVALID_EMAIL"));
        assertEquals(AuthError.USER_DISABLED, AuthError.fromFirebaseCode("ERROR_USER_DISABLED"));
        assertEquals(AuthError.EMAIL_IN_USE, AuthError.fromFirebaseCode("ERROR_EMAIL_ALREADY_IN_USE"));
        // نفس الخطأ لما الزائر يعمل حساب (linkWithCredential)
        assertEquals(AuthError.EMAIL_IN_USE, AuthError.fromFirebaseCode("ERROR_CREDENTIAL_ALREADY_IN_USE"));
        assertEquals(AuthError.WEAK_PASSWORD, AuthError.fromFirebaseCode("ERROR_WEAK_PASSWORD"));
        assertEquals(AuthError.TOO_MANY_REQUESTS, AuthError.fromFirebaseCode("ERROR_TOO_MANY_REQUESTS"));
        assertEquals(AuthError.NETWORK, AuthError.fromFirebaseCode("ERROR_NETWORK_REQUEST_FAILED"));
        assertEquals(AuthError.OPERATION_NOT_ALLOWED, AuthError.fromFirebaseCode("ERROR_OPERATION_NOT_ALLOWED"));
    }

    @Test
    public void authError_unknownOrNull() {
        assertEquals(AuthError.UNKNOWN, AuthError.fromFirebaseCode("SOMETHING_NEW"));
        assertEquals(AuthError.UNKNOWN, AuthError.fromFirebaseCode(null));
    }


    // ---------- PasswordStrength ----------

    @Test
    public void passwordStrength_levels() {
        assertEquals(PasswordStrength.Level.NONE, PasswordStrength.level(""));
        assertEquals(PasswordStrength.Level.WEAK, PasswordStrength.level("123"));
        assertEquals(PasswordStrength.Level.WEAK, PasswordStrength.level("123456"));
        assertEquals(PasswordStrength.Level.MEDIUM, PasswordStrength.level("abc123"));
        assertEquals(PasswordStrength.Level.STRONG, PasswordStrength.level("Daftari2026"));
        assertEquals(PasswordStrength.Level.STRONG, PasswordStrength.level("shop#2026xx"));
    }

    @Test
    public void passwordStrength_shortPassword_neverAboveWeak() {
        assertEquals(1, PasswordStrength.score("aB#1"));
    }

    @Test
    public void passwordStrength_scoreRange() {
        assertEquals(0, PasswordStrength.score(null));
        assertEquals(4, PasswordStrength.score("Abcdef1234!"));
    }

}
