package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: User Management & Authentication
 * Author: Kuvam
 * Description: Enum defining user roles within the platform.
 */
public enum UserRole {
    STUDENT,
    ADMIN;

    public static UserRole fromString(String roleStr) {
        if (roleStr != null) {
            for (UserRole r : values()) {
                if (r.name().equalsIgnoreCase(roleStr.trim())) {
                    return r;
                }
            }
        }
        return STUDENT;
    }
}
