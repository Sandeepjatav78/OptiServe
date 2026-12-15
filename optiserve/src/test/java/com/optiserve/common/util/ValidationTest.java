package com.optiserve.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The messages are the ones of the HTML/JS demo (validation.js). */
class ValidationTest {

    @Test
    void nameAllowsOnlyLettersAndSpacesWithMinimumThreeCharacters() {
        assertEquals("", Validation.name("Priya Singh"));
        assertEquals("Name is required", Validation.name("  "));
        assertEquals("Only alphabets and spaces are allowed", Validation.name("Priya99"));
        assertEquals("Minimum 3 characters required", Validation.name("Pi"));
    }

    @Test
    void emailNeedsAtSignAndDomain() {
        assertEquals("", Validation.email("nisha@optiserve.com"));
        assertEquals("Email is required", Validation.email(""));
        assertEquals("Enter a valid email address", Validation.email("nisha@optiserve"));
        assertEquals("Enter a valid email address", Validation.email("nisha optiserve.com"));
    }

    @Test
    void phoneNeedsTenDigitsStartingWithSixToNine() {
        assertEquals("", Validation.phone("9876543210"));
        assertEquals("Contact number is required", Validation.phone(null));
        assertEquals("Contact number must be 10 digits and start with 6-9", Validation.phone("5876543210"));
        assertEquals("Contact number must be 10 digits and start with 6-9", Validation.phone("98765"));
    }

    @Test
    void passwordNeedsSixCharacters() {
        assertEquals("", Validation.password("Admin@123"));
        assertEquals("Password is required", Validation.password(""));
        assertEquals("Minimum 6 characters required", Validation.password("abc"));
    }

    @Test
    void usernameMustBeLowerCaseButLoginAcceptsUpperCase() {
        assertEquals("", Validation.username("meera.iyer"));
        assertEquals("3-20 lowercase letters, digits, dot or underscore", Validation.username("Meera"));
        assertEquals("", Validation.loginUsername("SuperAdmin"));
        assertEquals("Username is required", Validation.loginUsername(" "));
        assertEquals("Enter a valid username", Validation.loginUsername("a b"));
    }

    @Test
    void idNumberDescriptionAndQuantity() {
        assertEquals("", Validation.idNumber("P500-01"));
        assertEquals("Enter 5-20 letters/digits", Validation.idNumber("P1"));
        assertEquals("", Validation.description("Fix the tap in room 402"));
        assertEquals("Description must be at least 10 characters", Validation.description("short"));
        assertEquals("", Validation.quantity("5"));
        assertEquals("Quantity must be greater than zero", Validation.quantity("0"));
        assertEquals("Enter a valid number", Validation.quantity("five"));
    }
}
