package com.skillswap.model;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Top-Rated Students
 * Author: Purva
 * Description: Encapsulates student ranking data including average rating and review count.
 *              Implements Comparable<StudentRatingSummary> for natural sorting on leaderboard.
 */
public class StudentRatingSummary implements Comparable<StudentRatingSummary> {

    private int studentId;
    private String fullName;
    private String department;
    private double averageRating;
    private int totalReviews;

    public StudentRatingSummary(int studentId, String fullName, String department, double averageRating, int totalReviews) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.department = department;
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDepartment() {
        return department;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    /**
     * Natural sorting: descending average rating; secondary descending total reviews.
     */
    @Override
    public int compareTo(StudentRatingSummary other) {
        int diff = Double.compare(other.averageRating, this.averageRating);
        if (diff != 0) return diff;
        return Integer.compare(other.totalReviews, this.totalReviews);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - ★ %.2f (%d reviews)",
                fullName, department, averageRating, totalReviews);
    }
}
