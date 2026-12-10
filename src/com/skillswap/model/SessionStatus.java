package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management
 * Author: Khushi
 * Description: Enum defining lifecycle status of a scheduled study session.
 */
public enum SessionStatus {
    SCHEDULED,
    COMPLETED,
    CANCELLED;

    public static SessionStatus fromString(String str) {
        if (str != null) {
            for (SessionStatus s : values()) {
                if (s.name().equalsIgnoreCase(str.trim())) {
                    return s;
                }
            }
        }
        return SCHEDULED;
    }
}
