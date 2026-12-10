package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Session Management
 * Author: Khushi
 * Description: Entity modeling a confirmed peer tutoring study session between teacher and learner.
 */
public class StudySession {

    private int sessionId;
    private Integer requestId;
    private int teacherStudentId;
    private String teacherName;
    private int learnerStudentId;
    private String learnerName;
    private int skillId;
    private String skillName;
    private Timestamp scheduledTime;
    private int durationMinutes;
    private String locationOrLink;
    private SessionStatus status;
    private String notes;

    public StudySession() {
        this.status = SessionStatus.SCHEDULED;
        this.durationMinutes = 60;
    }

    public StudySession(int sessionId, Integer requestId, int teacherStudentId, String teacherName,
                        int learnerStudentId, String learnerName, int skillId, String skillName,
                        Timestamp scheduledTime, int durationMinutes, String locationOrLink,
                        SessionStatus status, String notes) {
        this.sessionId = sessionId;
        this.requestId = requestId;
        this.teacherStudentId = teacherStudentId;
        this.teacherName = teacherName;
        this.learnerStudentId = learnerStudentId;
        this.learnerName = learnerName;
        this.skillId = skillId;
        this.skillName = skillName;
        this.scheduledTime = scheduledTime;
        this.durationMinutes = durationMinutes;
        this.locationOrLink = locationOrLink;
        this.status = status != null ? status : SessionStatus.SCHEDULED;
        this.notes = notes;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

    public int getTeacherStudentId() {
        return teacherStudentId;
    }

    public void setTeacherStudentId(int teacherStudentId) {
        this.teacherStudentId = teacherStudentId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getLearnerStudentId() {
        return learnerStudentId;
    }

    public void setLearnerStudentId(int learnerStudentId) {
        this.learnerStudentId = learnerStudentId;
    }

    public String getLearnerName() {
        return learnerName;
    }

    public void setLearnerName(String learnerName) {
        this.learnerName = learnerName;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public Timestamp getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(Timestamp scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getLocationOrLink() {
        return locationOrLink;
    }

    public void setLocationOrLink(String locationOrLink) {
        this.locationOrLink = locationOrLink;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return String.format("Session #%d: Teacher='%s', Learner='%s', Skill='%s', Time=%s, Status=%s",
                sessionId, teacherName, learnerName, skillName, scheduledTime, status);
    }
}
