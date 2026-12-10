package com.skillswap.service;

import java.util.List;
import java.util.Optional;
import com.skillswap.dao.RatingFeedbackDAO;
import com.skillswap.dao.StudySessionDAO;
import com.skillswap.dao.impl.RatingFeedbackDAOImpl;
import com.skillswap.dao.impl.StudySessionDAOImpl;
import com.skillswap.exception.InvalidRatingException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.RatingFeedback;
import com.skillswap.model.SessionStatus;
import com.skillswap.model.StudySession;
import com.skillswap.util.ValidationUtil;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Ratings & Feedback Service
 * Author: Purva
 * Description: Enables students to rate and review peers following completed sessions,
 *              prevents duplicate reviews, and calculates student rating averages.
 */
public class RatingService {

    private final RatingFeedbackDAO ratingDAO;
    private final StudySessionDAO sessionDAO;

    public RatingService() {
        this.ratingDAO = new RatingFeedbackDAOImpl();
        this.sessionDAO = new StudySessionDAOImpl();
    }

    public RatingService(RatingFeedbackDAO ratingDAO, StudySessionDAO sessionDAO) {
        this.ratingDAO = ratingDAO;
        this.sessionDAO = sessionDAO;
    }

    /**
     * Submits a rating and written feedback for a completed study session.
     */
    public RatingFeedback submitFeedback(int sessionId, int reviewerStudentId, int ratingStars, String comments)
            throws InvalidRatingException, ValidationException {

        // Validate stars 1-5
        ValidationUtil.validateRatingStars(ratingStars);
        ValidationUtil.requireNonEmpty(comments, "Feedback comments");

        Optional<StudySession> sessionOpt = sessionDAO.findById(sessionId);
        if (sessionOpt.isEmpty()) {
            throw new InvalidRatingException("Session #" + sessionId + " not found.");
        }

        StudySession session = sessionOpt.get();

        // Enforce that only COMPLETED sessions can be rated
        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new InvalidRatingException("You can only submit ratings for COMPLETED sessions. Current status: " + session.getStatus());
        }

        // Reviewer must be a session participant
        if (session.getTeacherStudentId() != reviewerStudentId && session.getLearnerStudentId() != reviewerStudentId) {
            throw new InvalidRatingException("You cannot rate a session in which you did not participate.");
        }

        // Prevent duplicate rating by the same reviewer for the same session
        if (ratingDAO.hasReviewedSession(sessionId, reviewerStudentId)) {
            throw new InvalidRatingException("You have already submitted feedback for session #" + sessionId);
        }

        // Determine reviewee (if reviewer is learner -> reviewee is teacher; and vice-versa)
        int revieweeStudentId = (session.getTeacherStudentId() == reviewerStudentId)
                ? session.getLearnerStudentId()
                : session.getTeacherStudentId();

        RatingFeedback feedback = new RatingFeedback();
        feedback.setSessionId(sessionId);
        feedback.setReviewerStudentId(reviewerStudentId);
        feedback.setRevieweeStudentId(revieweeStudentId);
        feedback.setRatingStars(ratingStars);
        feedback.setComments(comments);

        int feedbackId = ratingDAO.createRating(feedback);
        feedback.setFeedbackId(feedbackId);

        return feedback;
    }

    /**
     * Retrieves all feedback and reviews received by a student.
     */
    public List<RatingFeedback> getStudentReviews(int studentId) {
        return ratingDAO.findReviewsReceivedByStudent(studentId);
    }

    /**
     * Computes the average rating score of a student.
     */
    public double getAverageRating(int studentId) {
        return ratingDAO.calculateAverageRating(studentId);
    }
}
