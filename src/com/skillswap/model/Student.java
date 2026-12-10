package com.skillswap.model;

import java.util.ArrayList;
import java.util.List;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Profile Model (OOP: Inheritance & Polymorphism)
 * Author: Kuvam
 * Description: Subclass representing a student participant, inheriting from User.
 *              Contains academic details (rollNumber, department, semester) and
 *              collections of teach/learn skills. Demonstrates polymorphism.
 */
public class Student extends User {

    private String rollNumber;
    private String department;
    private int semester;
    private String bio;
    private List<StudentSkill> teachingSkills;
    private List<StudentSkill> learningSkills;

    public Student() {
        super();
        this.teachingSkills = new ArrayList<>();
        this.learningSkills = new ArrayList<>();
    }

    public Student(int userId, String username, String passwordHash, String fullName,
                   String email, String phone, String rollNumber, String department, int semester, String bio) {
        super(userId, username, passwordHash, fullName, email, phone, UserRole.STUDENT);
        this.rollNumber = rollNumber;
        this.department = department;
        this.semester = semester;
        this.bio = bio;
        this.teachingSkills = new ArrayList<>();
        this.learningSkills = new ArrayList<>();
    }

    @Override
    public String getDisplayRoleTitle() {
        return "Student (" + department + " - Sem " + semester + ")";
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public String getBio() {
        return bio != null ? bio : "";
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<StudentSkill> getTeachingSkills() {
        return teachingSkills;
    }

    public void setTeachingSkills(List<StudentSkill> teachingSkills) {
        this.teachingSkills = teachingSkills != null ? teachingSkills : new ArrayList<>();
    }

    public List<StudentSkill> getLearningSkills() {
        return learningSkills;
    }

    public void setLearningSkills(List<StudentSkill> learningSkills) {
        this.learningSkills = learningSkills != null ? learningSkills : new ArrayList<>();
    }

    @Override
    public String toString() {
        return String.format("Student[id=%d, roll='%s', name='%s', dept='%s', sem=%d]",
                getUserId(), rollNumber, getFullName(), department, semester);
    }
}
