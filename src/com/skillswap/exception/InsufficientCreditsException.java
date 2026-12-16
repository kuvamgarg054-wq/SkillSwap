package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking
 * Author: Khushi
 * Description: Custom checked exception thrown when a student lacks enough time credits
 *              or attempts an invalid credit transaction.
 */
public class InsufficientCreditsException extends Exception {

    public InsufficientCreditsException(String message) {
        super(message);
    }
}
