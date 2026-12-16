package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Admin Management & Monitoring
 * Author: Kuvam
 * Description: Entity recording administrative actions for platform monitoring and auditing.
 */
public class AdminActivityLog {

    private int logId;
    private int adminId;
    private String adminName;
    private String actionType;
    private String targetInfo;
    private Timestamp createdAt;

    public AdminActivityLog() {}

    public AdminActivityLog(int logId, int adminId, String adminName,
                            String actionType, String targetInfo, Timestamp createdAt) {
        this.logId = logId;
        this.adminId = adminId;
        this.adminName = adminName;
        this.actionType = actionType;
        this.targetInfo = targetInfo;
        this.createdAt = createdAt;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getTargetInfo() {
        return targetInfo;
    }

    public void setTargetInfo(String targetInfo) {
        this.targetInfo = targetInfo;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
