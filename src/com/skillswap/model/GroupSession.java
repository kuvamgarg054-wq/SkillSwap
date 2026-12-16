package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions
 * Author: Khushi
 * Description: Entity modeling a multi-student group workshop or peer study circle.
 */
public class GroupSession {

    private int groupSessionId;
    private int hostStudentId;
    private String hostName;
    private int skillId;
    private String skillName;
    private String title;
    private String description;
    private Timestamp scheduledTime;
    private int durationMinutes;
    private String locationOrLink;
    private int maxCapacity;
    private int currentParticipants;
    private SessionStatus status;

    public GroupSession() {
        this.status = SessionStatus.SCHEDULED;
        this.durationMinutes = 60;
        this.maxCapacity = 10;
    }

    public GroupSession(int groupSessionId, int hostStudentId, String hostName,
                        int skillId, String skillName, String title, String description,
                        Timestamp scheduledTime, int durationMinutes, String locationOrLink,
                        int maxCapacity, int currentParticipants, SessionStatus status) {
        this.groupSessionId = groupSessionId;
        this.hostStudentId = hostStudentId;
        this.hostName = hostName;
        this.skillId = skillId;
        this.skillName = skillName;
        this.title = title;
        this.description = description;
        this.scheduledTime = scheduledTime;
        this.durationMinutes = durationMinutes;
        this.locationOrLink = locationOrLink;
        this.maxCapacity = maxCapacity;
        this.currentParticipants = currentParticipants;
        this.status = status != null ? status : SessionStatus.SCHEDULED;
    }

    public int getGroupSessionId() {
        return groupSessionId;
    }

    public void setGroupSessionId(int groupSessionId) {
        this.groupSessionId = groupSessionId;
    }

    public int getHostStudentId() {
        return hostStudentId;
    }

    public void setHostStudentId(int hostStudentId) {
        this.hostStudentId = hostStudentId;
    }

    public String getHostName() {
        return hostName;
    }

    public void setHostName(String hostName) {
        this.hostName = hostName;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public int getCurrentParticipants() {
        return currentParticipants;
    }

    public void setCurrentParticipants(int currentParticipants) {
        this.currentParticipants = currentParticipants;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }
}
