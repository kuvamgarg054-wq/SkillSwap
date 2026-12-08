package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Registration & Profile Management
 * Author: Kuvam
 * Description: Custom checked exception thrown when user input violates validation
 *              rules (e.g., invalid email, weak password, duplicate roll number).
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
