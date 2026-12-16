package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Management
 * Author: Priyanshi
 * Description: Associates a Student with a Skill, recording whether it is a TEACH or LEARN
 *              skill along with level of proficiency and years of experience.
 */
public class StudentSkill {

    private int id;
    private int studentId;
    private Skill skill;
    private SkillType skillType;
    private SkillLevel skillLevel;
    private double yearsExperience;
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;
    private String studentName; // Optional display helper for admin review

    public StudentSkill() {}

    public StudentSkill(int id, int studentId, Skill skill, SkillType skillType, SkillLevel skillLevel, double yearsExperience) {
        this.id = id;
        this.studentId = studentId;
        this.skill = skill;
        this.skillType = skillType;
        this.skillLevel = skillLevel;
        this.yearsExperience = yearsExperience;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public SkillType getSkillType() {
        return skillType;
    }

    public void setSkillType(SkillType skillType) {
        this.skillType = skillType;
    }

    public SkillLevel getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(SkillLevel skillLevel) {
        this.skillLevel = skillLevel;
    }

    public double getYearsExperience() {
        return yearsExperience;
    }

    public void setYearsExperience(double yearsExperience) {
        this.yearsExperience = yearsExperience;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus != null ? verificationStatus : VerificationStatus.PENDING;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus != null ? verificationStatus : VerificationStatus.PENDING;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    @Override
    public String toString() {
        String skillName = (skill != null) ? skill.getSkillName() : "Unknown";
        return String.format("%s (%s | Level: %s | %.1f yrs)", skillName, skillType, skillLevel, yearsExperience);
    }
}
