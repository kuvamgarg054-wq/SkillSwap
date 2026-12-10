package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests
 * Author: Khushi
 * Description: Entity modeling a peer learning exchange request sent between students.
 */
public class LearningRequest {

    private int requestId;
    private int senderStudentId;
    private String senderName;
    private int receiverStudentId;
    private String receiverName;
    private int skillId;
    private String skillName;
    private String message;
    private RequestStatus status;
    private Timestamp createdAt;

    public LearningRequest() {
        this.status = RequestStatus.PENDING;
    }

    public LearningRequest(int requestId, int senderStudentId, String senderName,
                           int receiverStudentId, String receiverName,
                           int skillId, String skillName, String message,
                           RequestStatus status, Timestamp createdAt) {
        this.requestId = requestId;
        this.senderStudentId = senderStudentId;
        this.senderName = senderName;
        this.receiverStudentId = receiverStudentId;
        this.receiverName = receiverName;
        this.skillId = skillId;
        this.skillName = skillName;
        this.message = message;
        this.status = status != null ? status : RequestStatus.PENDING;
        this.createdAt = createdAt;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getSenderStudentId() {
        return senderStudentId;
    }

    public void setSenderStudentId(int senderStudentId) {
        this.senderStudentId = senderStudentId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public int getReceiverStudentId() {
        return receiverStudentId;
    }

    public void setReceiverStudentId(int receiverStudentId) {
        this.receiverStudentId = receiverStudentId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Request #%d: [%s -> %s] for Skill '%s' (%s)",
                requestId, senderName, receiverName, skillName, status);
    }
}
