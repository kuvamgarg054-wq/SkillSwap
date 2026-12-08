package com.skillswap.util;

import java.util.regex.Pattern;
import com.skillswap.exception.ValidationException;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Input Validation & String Processing
 * Author: Kuvam
 * Description: Utility class providing robust validation methods using String manipulation,
 *              regular expressions, and range checks. Demonstrates String methods and custom exceptions.
 */
public class ValidationUtil {

    // Regex for basic email format validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Regex for 10-digit Indian mobile numbers
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");

    // Regex for username: alphanumeric and underscore, 3-20 chars
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    // Private constructor to prevent instantiation (Utility class)
    private ValidationUtil() {}

    /**
     * Validates non-empty string.
     */
    public static String requireNonEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty or blank.");
        }
        return value.trim();
    }

    /**
     * Validates username format.
     */
    public static void validateUsername(String username) throws ValidationException {
        requireNonEmpty(username, "Username");
        if (!USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new ValidationException("Username must be 3-20 characters long and contain only letters, numbers, or underscores.");
        }
    }

    /**
     * Validates password strength (min 6 chars, non-blank).
     */
    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.trim().length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
    }

    /**
     * Validates email address format.
     */
    public static void validateEmail(String email) throws ValidationException {
        requireNonEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format. Example: student@college.edu");
        }
    }

    /**
     * Validates phone number format.
     */
    public static void validatePhone(String phone) throws ValidationException {
        requireNonEmpty(phone, "Phone");
        String sanitized = phone.replaceAll("[\\s-]", "");
        if (!PHONE_PATTERN.matcher(sanitized).matches()) {
            throw new ValidationException("Invalid phone number. Must be a 10-digit mobile number starting with 6-9.");
        }
    }

    /**
     * Validates student roll number format.
     */
    public static void validateRollNumber(String rollNumber) throws ValidationException {
        requireNonEmpty(rollNumber, "Roll Number");
        if (rollNumber.trim().length() < 3 || rollNumber.trim().length() > 30) {
            throw new ValidationException("Roll number must be between 3 and 30 characters.");
        }
    }

    /**
     * Validates college semester range (1 to 8).
     */
    public static void validateSemester(int semester) throws ValidationException {
        if (semester < 1 || semester > 8) {
            throw new ValidationException("Semester must be between 1 and 8.");
        }
    }

    /**
     * Validates rating stars range (1 to 5).
     */
    public static void validateRatingStars(int stars) throws ValidationException {
        if (stars < 1 || stars > 5) {
            throw new ValidationException("Rating stars must be an integer between 1 and 5.");
        }
    }
}
