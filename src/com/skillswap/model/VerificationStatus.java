package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Verification
 * Author: Kuvam
 * Description: Enum representing verification state of a student's submitted skill.
 */
public enum VerificationStatus {
    PENDING,
    VERIFIED,
    REJECTED;

    public static VerificationStatus fromString(String str) {
        if (str != null) {
            for (VerificationStatus vs : values()) {
                if (vs.name().equalsIgnoreCase(str.trim())) {
                    return vs;
                }
            }
        }
        return PENDING;
    }
}
