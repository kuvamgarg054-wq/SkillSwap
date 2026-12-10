package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Registration & Login / Authentication
 * Author: Kuvam
 * Description: Custom checked exception thrown when authentication fails due to
 *              invalid credentials, inactive account, or unauthenticated session.
 */
public class AuthenticationException extends Exception {

    public AuthenticationException(String message) {
        super(message);
    }
}
