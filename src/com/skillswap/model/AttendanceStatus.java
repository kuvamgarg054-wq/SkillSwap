package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions
 * Author: Khushi
 * Description: Enum tracking participant registration and attendance status in a group session.
 */
public enum AttendanceStatus {
    REGISTERED,
    ATTENDED,
    ABSENT,
    CANCELLED;

    public static AttendanceStatus fromString(String str) {
        if (str != null) {
            for (AttendanceStatus status : values()) {
                if (status.name().equalsIgnoreCase(str.trim())) {
                    return status;
                }
            }
        }
        return REGISTERED;
    }
}
