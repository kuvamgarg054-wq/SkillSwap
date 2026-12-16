package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Group Learning Sessions
 * Author: Khushi
 * Description: Entity linking a student participant to a group learning session with attendance status.
 */
public class GroupParticipant {

    private int id;
    private int groupSessionId;
    private int studentId;
    private String studentName;
    private String rollNumber;
    private AttendanceStatus attendanceStatus;
    private Timestamp joinedAt;

    public GroupParticipant() {
        this.attendanceStatus = AttendanceStatus.REGISTERED;
    }

    public GroupParticipant(int id, int groupSessionId, int studentId, String studentName,
                            String rollNumber, AttendanceStatus attendanceStatus, Timestamp joinedAt) {
        this.id = id;
        this.groupSessionId = groupSessionId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.attendanceStatus = attendanceStatus != null ? attendanceStatus : AttendanceStatus.REGISTERED;
        this.joinedAt = joinedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getGroupSessionId() {
        return groupSessionId;
    }

    public void setGroupSessionId(int groupSessionId) {
        this.groupSessionId = groupSessionId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public AttendanceStatus getAttendanceStatus() {
        return attendanceStatus;
    }

    public void setAttendanceStatus(AttendanceStatus attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public Timestamp getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(Timestamp joinedAt) {
        this.joinedAt = joinedAt;
    }
}
