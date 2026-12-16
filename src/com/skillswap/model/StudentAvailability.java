package com.skillswap.model;

import java.sql.Time;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Availability & Scheduling
 * Author: Priyanshi
 * Description: Represents a weekly recurring availability slot for a student,
 *              including day of week, start/end times, and preferred session mode.
 */
public class StudentAvailability {

    private int availabilityId;
    private int studentId;
    private String dayOfWeek;
    private Time startTime;
    private Time endTime;
    private String preferredMode; // ONLINE, IN_PERSON, ANY
    private boolean active;

    public StudentAvailability() {
        this.preferredMode = "ANY";
        this.active = true;
    }

    public StudentAvailability(int availabilityId, int studentId, String dayOfWeek,
                               Time startTime, Time endTime, String preferredMode, boolean active) {
        this.availabilityId = availabilityId;
        this.studentId = studentId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.preferredMode = preferredMode != null ? preferredMode : "ANY";
        this.active = active;
    }

    public int getAvailabilityId() {
        return availabilityId;
    }

    public void setAvailabilityId(int availabilityId) {
        this.availabilityId = availabilityId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Time getStartTime() {
        return startTime;
    }

    public void setStartTime(Time startTime) {
        this.startTime = startTime;
    }

    public Time getEndTime() {
        return endTime;
    }

    public void setEndTime(Time endTime) {
        this.endTime = endTime;
    }

    public String getPreferredMode() {
        return preferredMode;
    }

    public void setPreferredMode(String preferredMode) {
        this.preferredMode = preferredMode;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return String.format("%s %s - %s (%s)", dayOfWeek, startTime, endTime, preferredMode);
    }
}
