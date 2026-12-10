package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Ratings & Feedback
 * Author: Purva
 * Description: Custom checked exception thrown when rating values are out of bounds (1-5)
 *              or when a student attempts to review an incomplete session or unauthorized peer.
 */
public class InvalidRatingException extends Exception {

    public InvalidRatingException(String message) {
        super(message);
    }
}
