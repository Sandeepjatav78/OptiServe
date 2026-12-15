package com.optiserve.common.util;

import java.util.regex.Pattern;

/**
 * Input rules, the same as the validations of the HTML/JS demo (validation.js).
 * Every method returns "" when the value is fine, otherwise the message to show.
 */
public final class Validation {

    private static final Pattern NAME = Pattern.compile("^[A-Za-z ]+$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern USERNAME = Pattern.compile("^[a-z0-9._]{3,20}$");
    private static final Pattern ID_NUMBER = Pattern.compile("^[A-Za-z0-9\\-]{5,20}$");

    private Validation() {
    }

    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String name(String value) {
        if (isEmpty(value)) {
            return "Name is required";
        }
        String name = value.trim();
        if (!NAME.matcher(name).matches()) {
            return "Only alphabets and spaces are allowed";
        }
        return name.length() < 3 ? "Minimum 3 characters required" : "";
    }

    public static String email(String value) {
        if (isEmpty(value)) {
            return "Email is required";
        }
        return EMAIL.matcher(value.trim()).matches() ? "" : "Enter a valid email address";
    }

    public static String phone(String value) {
        if (isEmpty(value)) {
            return "Contact number is required";
        }
        return PHONE.matcher(value.trim()).matches() ? "" : "Contact number must be 10 digits and start with 6-9";
    }

    public static String password(String value) {
        if (isEmpty(value)) {
            return "Password is required";
        }
        return value.length() < 6 ? "Minimum 6 characters required" : "";
    }

    /** Username when an account is created: lowercase only. */
    public static String username(String value) {
        if (isEmpty(value)) {
            return "Username is required";
        }
        return USERNAME.matcher(value.trim()).matches() ? "" : "3-20 lowercase letters, digits, dot or underscore";
    }

    /** Username typed at login: upper case is accepted and treated as lower case. */
    public static String loginUsername(String value) {
        if (isEmpty(value)) {
            return "Username is required";
        }
        return USERNAME.matcher(value.trim().toLowerCase()).matches() ? "" : "Enter a valid username";
    }

    /** Guest ID number: letters, digits and dashes, 5-20 characters. */
    public static String idNumber(String value) {
        if (isEmpty(value)) {
            return "This field is required";
        }
        return ID_NUMBER.matcher(value.trim()).matches() ? "" : "Enter 5-20 letters/digits";
    }

    public static String description(String value) {
        if (isEmpty(value)) {
            return "Description is required";
        }
        return value.trim().length() < 10 ? "Description must be at least 10 characters" : "";
    }

    /** A quantity: a number greater than zero. */
    public static String quantity(String value) {
        if (isEmpty(value)) {
            return "Quantity is required";
        }
        try {
            return Double.parseDouble(value.trim()) > 0 ? "" : "Quantity must be greater than zero";
        } catch (NumberFormatException e) {
            return "Enter a valid number";
        }
    }
}
