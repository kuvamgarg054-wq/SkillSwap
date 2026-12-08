package com.skillswap.exception;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management & Matching
 * Author: Priyanshi
 * Description: Custom checked exception thrown when a requested skill identifier
 *              or skill name is not found in the master catalog or student profile.
 */
public class SkillNotFoundException extends Exception {

    public SkillNotFoundException(String message) {
        super(message);
    }
}
