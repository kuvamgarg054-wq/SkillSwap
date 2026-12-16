package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Smart Skill Matching Preferences
 * Author: Priyanshi
 * Description: Stores student matching preferences used to compute personalized
 *              compatibility percentages.
 */
public class MatchingPreference {

    private int studentId;
    private String preferredMode; // ONLINE, IN_PERSON, ANY
    private boolean preferSameDepartment;
    private SkillLevel minTeacherLevel;

    public MatchingPreference() {
        this.preferredMode = "ANY";
        this.preferSameDepartment = false;
        this.minTeacherLevel = SkillLevel.BEGINNER;
    }

    public MatchingPreference(int studentId, String preferredMode,
                              boolean preferSameDepartment, SkillLevel minTeacherLevel) {
        this.studentId = studentId;
        this.preferredMode = preferredMode != null ? preferredMode : "ANY";
        this.preferSameDepartment = preferSameDepartment;
        this.minTeacherLevel = minTeacherLevel != null ? minTeacherLevel : SkillLevel.BEGINNER;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getPreferredMode() {
        return preferredMode;
    }

    public void setPreferredMode(String preferredMode) {
        this.preferredMode = preferredMode;
    }

    public boolean isPreferSameDepartment() {
        return preferSameDepartment;
    }

    public void setPreferSameDepartment(boolean preferSameDepartment) {
        this.preferSameDepartment = preferSameDepartment;
    }

    public SkillLevel getMinTeacherLevel() {
        return minTeacherLevel;
    }

    public void setMinTeacherLevel(SkillLevel minTeacherLevel) {
        this.minTeacherLevel = minTeacherLevel;
    }
}
