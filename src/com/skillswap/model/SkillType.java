package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management
 * Author: Priyanshi
 * Description: Enum defining whether a skill is offered to teach or sought to learn.
 */
public enum SkillType {
    TEACH,
    LEARN;

    public static SkillType fromString(String str) {
        if (str != null) {
            for (SkillType st : values()) {
                if (st.name().equalsIgnoreCase(str.trim())) {
                    return st;
                }
            }
        }
        return TEACH;
    }
}
