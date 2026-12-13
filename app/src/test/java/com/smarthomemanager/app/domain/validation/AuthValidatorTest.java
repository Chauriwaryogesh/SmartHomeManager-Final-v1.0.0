package com.smarthomemanager.app.domain.validation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AuthValidatorTest {

    @Test
    public void validateName_acceptsValidName() {
        assertTrue(AuthValidator.validateName("Yogesh Chouriwar").isValid());
    }

    @Test
    public void validateName_rejectsBlankAndShortNames() {
        assertFalse(AuthValidator.validateName("").isValid());
        assertFalse(AuthValidator.validateName("A").isValid());
        assertFalse(AuthValidator.validateName(null).isValid());
    }

    @Test
    public void validateEmail_acceptsStandardEmails() {
        assertTrue(AuthValidator.validateEmail("owner@smarthome.in").isValid());
        assertTrue(AuthValidator.validateEmail("user.name+tag@example.co.in").isValid());
    }

    @Test
    public void validateEmail_rejectsMalformedEmails() {
        assertFalse(AuthValidator.validateEmail("").isValid());
        assertFalse(AuthValidator.validateEmail("invalid-email").isValid());
        assertFalse(AuthValidator.validateEmail("user@domain").isValid());
    }

    @Test
    public void validatePassword_enforcesStrengthRules() {
        assertTrue(AuthValidator.validatePassword("HomeSafe123").isValid());
        assertFalse(AuthValidator.validatePassword("short1A").isValid());
        assertFalse(AuthValidator.validatePassword("alllowercase123").isValid());
        assertFalse(AuthValidator.validatePassword("ALLUPPERCASE123").isValid());
        assertFalse(AuthValidator.validatePassword("NoDigitsHere").isValid());
    }

    @Test
    public void validateConfirmPassword_matchesExactPassword() {
        assertTrue(AuthValidator.validateConfirmPassword("HomeSafe123", "HomeSafe123").isValid());
        assertFalse(AuthValidator.validateConfirmPassword("HomeSafe123", "Different123").isValid());
    }

    @Test
    public void validateOptionalPhone_acceptsBlankOrValidPhone() {
        assertTrue(AuthValidator.validateOptionalPhone("").isValid());
        assertTrue(AuthValidator.validateOptionalPhone("+919876543210").isValid());
        assertTrue(AuthValidator.validateOptionalPhone("9876543210").isValid());
        assertFalse(AuthValidator.validateOptionalPhone("12345").isValid());
    }
}
