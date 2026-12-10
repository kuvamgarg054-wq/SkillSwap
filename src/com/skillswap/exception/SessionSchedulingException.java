package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management
 * Author: Khushi
 * Description: Custom checked exception thrown when scheduling a study session fails,
 *              such as when timing conflicts occur or the request is not in ACCEPTED state.
 */
public class SessionSchedulingException extends Exception {

    public SessionSchedulingException(String message) {
        super(message);
    }
}
