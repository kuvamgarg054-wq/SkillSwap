package com.skillswap.model;

import java.util.Map;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Statistics
 * Author: Purva
 * Description: Aggregate platform metrics: total students, total skills, total requests,
 *              total sessions, completed sessions, and total ratings submitted.
 */
public class PlatformStatistics {

    private int totalStudents;
    private int totalSkills;
    private int totalRequests;
    private int totalSessions;
    private int totalCompletedSessions;
    private int totalRatings;
    private double platformAverageRating;
    private Map<String, Integer> departmentDistribution;

    public PlatformStatistics() {}

    public PlatformStatistics(int totalStudents, int totalSkills, int totalRequests,
                              int totalSessions, int totalCompletedSessions, int totalRatings,
                              double platformAverageRating, Map<String, Integer> departmentDistribution) {
        this.totalStudents = totalStudents;
        this.totalSkills = totalSkills;
        this.totalRequests = totalRequests;
        this.totalSessions = totalSessions;
        this.totalCompletedSessions = totalCompletedSessions;
        this.totalRatings = totalRatings;
        this.platformAverageRating = platformAverageRating;
        this.departmentDistribution = departmentDistribution;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getTotalSkills() {
        return totalSkills;
    }

    public void setTotalSkills(int totalSkills) {
        this.totalSkills = totalSkills;
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(int totalRequests) {
        this.totalRequests = totalRequests;
    }

    public int getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(int totalSessions) {
        this.totalSessions = totalSessions;
    }

    public int getTotalCompletedSessions() {
        return totalCompletedSessions;
    }

    public void setTotalCompletedSessions(int totalCompletedSessions) {
        this.totalCompletedSessions = totalCompletedSessions;
    }

    public int getTotalRatings() {
        return totalRatings;
    }

    public void setTotalRatings(int totalRatings) {
        this.totalRatings = totalRatings;
    }

    public double getPlatformAverageRating() {
        return platformAverageRating;
    }

    public void setPlatformAverageRating(double platformAverageRating) {
        this.platformAverageRating = platformAverageRating;
    }

    public Map<String, Integer> getDepartmentDistribution() {
        return departmentDistribution;
    }

    public void setDepartmentDistribution(Map<String, Integer> departmentDistribution) {
        this.departmentDistribution = departmentDistribution;
    }
}
