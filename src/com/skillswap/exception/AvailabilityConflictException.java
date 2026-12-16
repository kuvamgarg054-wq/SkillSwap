package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Availability & Scheduling
 * Author: Priyanshi
 * Description: Custom checked exception thrown when a requested time slot overlaps
 *              with an existing study session or availability slot.
 */
public class AvailabilityConflictException extends Exception {

    public AvailabilityConflictException(String message) {
        super(message);
    }
}
