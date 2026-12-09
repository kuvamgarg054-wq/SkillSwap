package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests
 * Author: Khushi
 * Description: Enum defining lifecycle status of a learning request.
 */
public enum RequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    CANCELLED;

    public static RequestStatus fromString(String str) {
        if (str != null) {
            for (RequestStatus rs : values()) {
                if (rs.name().equalsIgnoreCase(str.trim())) {
                    return rs;
                }
            }
        }
        return PENDING;
    }
}
