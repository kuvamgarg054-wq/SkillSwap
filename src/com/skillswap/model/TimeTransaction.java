package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking
 * Author: Khushi
 * Description: Immutable ledger record of a time-credit transfer between peers.
 */
public class TimeTransaction {

    private int transactionId;
    private Integer fromStudentId;
    private String fromStudentName;
    private Integer toStudentId;
    private String toStudentName;
    private Integer sessionId;
    private double credits;
    private TransactionType transactionType;
    private String description;
    private Timestamp createdAt;

    public TimeTransaction() {}

    public TimeTransaction(int transactionId, Integer fromStudentId, String fromStudentName,
                           Integer toStudentId, String toStudentName, Integer sessionId,
                           double credits, TransactionType transactionType,
                           String description, Timestamp createdAt) {
        this.transactionId = transactionId;
        this.fromStudentId = fromStudentId;
        this.fromStudentName = fromStudentName;
        this.toStudentId = toStudentId;
        this.toStudentName = toStudentName;
        this.sessionId = sessionId;
        this.credits = credits;
        this.transactionType = transactionType;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getFromStudentId() {
        return fromStudentId;
    }

    public void setFromStudentId(Integer fromStudentId) {
        this.fromStudentId = fromStudentId;
    }

    public String getFromStudentName() {
        return fromStudentName;
    }

    public void setFromStudentName(String fromStudentName) {
        this.fromStudentName = fromStudentName;
    }

    public Integer getToStudentId() {
        return toStudentId;
    }

    public void setToStudentId(Integer toStudentId) {
        this.toStudentId = toStudentId;
    }

    public String getToStudentName() {
        return toStudentName;
    }

    public void setToStudentName(String toStudentName) {
        this.toStudentName = toStudentName;
    }

    public Integer getSessionId() {
        return sessionId;
    }

    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
    }

    public double getCredits() {
        return credits;
    }

    public void setCredits(double credits) {
        this.credits = credits;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
