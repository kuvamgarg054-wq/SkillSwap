package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Notification Management
 * Author: Kuvam
 * Description: Enum categorizing platform notifications delivered to users.
 */
public enum NotificationType {
    REQUEST_NEW,
    REQUEST_ACCEPTED,
    REQUEST_REJECTED,
    SESSION_SCHEDULED,
    SESSION_REMINDER,
    GROUP_ACTIVITY,
    SKILL_VERIFICATION,
    SYSTEM;

    public static NotificationType fromString(String str) {
        if (str != null) {
            for (NotificationType nt : values()) {
                if (nt.name().equalsIgnoreCase(str.trim())) {
                    return nt;
                }
            }
        }
        return SYSTEM;
    }
}
