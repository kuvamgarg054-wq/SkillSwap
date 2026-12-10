package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests
 * Author: Khushi
 * Description: Custom checked exception thrown when a request action cannot be
 *              performed (e.g., self-request, invalid status transition, duplicate request).
 */
public class RequestException extends Exception {

    public RequestException(String message) {
        super(message);
    }
}
