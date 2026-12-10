package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management
 * Author: Priyanshi
 * Description: Enum defining student proficiency level with numeric weight used in
 *              skill matching score calculations (Lecture 5 & 10).
 */
public enum SkillLevel {
    BEGINNER(1, "Beginner (Fundamentals)"),
    INTERMEDIATE(2, "Intermediate (Practical competence)"),
    ADVANCED(3, "Advanced (Proficient / Project ready)"),
    EXPERT(4, "Expert (In-depth mastery / Teaching ready)");

    private final int weight;
    private final String description;

    SkillLevel(int weight, String description) {
        this.weight = weight;
        this.description = description;
    }

    public int getWeight() {
        return weight;
    }

    public String getDescription() {
        return description;
    }

    public static SkillLevel fromString(String str) {
        if (str != null) {
            for (SkillLevel sl : values()) {
                if (sl.name().equalsIgnoreCase(str.trim())) {
                    return sl;
                }
            }
        }
        return BEGINNER;
    }
}
