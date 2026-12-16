package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking
 * Author: Khushi
 * Description: Represents a student's time-banking credit wallet balance.
 */
public class TimeWallet {

    private int studentId;
    private double balanceCredits;
    private double totalEarned;
    private double totalSpent;
    private Timestamp updatedAt;

    public TimeWallet() {
        this.balanceCredits = 5.0;
    }

    public TimeWallet(int studentId, double balanceCredits, double totalEarned, double totalSpent, Timestamp updatedAt) {
        this.studentId = studentId;
        this.balanceCredits = balanceCredits;
        this.totalEarned = totalEarned;
        this.totalSpent = totalSpent;
        this.updatedAt = updatedAt;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public double getBalanceCredits() {
        return balanceCredits;
    }

    public void setBalanceCredits(double balanceCredits) {
        this.balanceCredits = balanceCredits;
    }

    public double getTotalEarned() {
        return totalEarned;
    }

    public void setTotalEarned(double totalEarned) {
        this.totalEarned = totalEarned;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
