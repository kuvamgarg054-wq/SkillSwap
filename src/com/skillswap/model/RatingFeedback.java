package com.skillswap.model;

import java.sql.Timestamp;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Ratings & Feedback
 * Author: Purva
 * Description: Entity capturing rating stars (1-5) and feedback comments
 *              submitted after completing a study session.
 */
public class RatingFeedback {

    private int feedbackId;
    private int sessionId;
    private int reviewerStudentId;
    private String reviewerName;
    private int revieweeStudentId;
    private String revieweeName;
    private int ratingStars;
    private String comments;
    private Timestamp createdAt;

    public RatingFeedback() {}

    public RatingFeedback(int feedbackId, int sessionId, int reviewerStudentId, String reviewerName,
                          int revieweeStudentId, String revieweeName, int ratingStars,
                          String comments, Timestamp createdAt) {
        this.feedbackId = feedbackId;
        this.sessionId = sessionId;
        this.reviewerStudentId = reviewerStudentId;
        this.reviewerName = reviewerName;
        this.revieweeStudentId = revieweeStudentId;
        this.revieweeName = revieweeName;
        this.ratingStars = ratingStars;
        this.comments = comments;
        this.createdAt = createdAt;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getReviewerStudentId() {
        return reviewerStudentId;
    }

    public void setReviewerStudentId(int reviewerStudentId) {
        this.reviewerStudentId = reviewerStudentId;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public int getRevieweeStudentId() {
        return revieweeStudentId;
    }

    public void setRevieweeStudentId(int revieweeStudentId) {
        this.revieweeStudentId = revieweeStudentId;
    }

    public String getRevieweeName() {
        return revieweeName;
    }

    public void setRevieweeName(String revieweeName) {
        this.revieweeName = revieweeName;
    }

    public int getRatingStars() {
        return ratingStars;
    }

    public void setRatingStars(int ratingStars) {
        this.ratingStars = ratingStars;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Rating %d/5 by %s to %s: \"%s\"",
                ratingStars, reviewerName, revieweeName, comments);
    }
}
