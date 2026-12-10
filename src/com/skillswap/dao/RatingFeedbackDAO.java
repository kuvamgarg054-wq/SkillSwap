package com.skillswap.dao;

import java.util.List;
import java.util.Optional;
import com.skillswap.model.RatingFeedback;
import com.skillswap.model.StudentRatingSummary;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Ratings & Feedback DAO Interface
 * Author: Purva
 * Description: Data Access Object interface for submitting reviews and calculating student rating aggregates.
 */
public interface RatingFeedbackDAO {

    /**
     * Records a new rating and feedback entry for a completed session.
     */
    int createRating(RatingFeedback rating);

    /**
     * Checks if reviewer has already rated this session.
     */
    boolean hasReviewedSession(int sessionId, int reviewerStudentId);

    /**
     * Retrieves all reviews received by a particular student.
     */
    List<RatingFeedback> findReviewsReceivedByStudent(int revieweeStudentId);

    /**
     * Calculates the average rating for a student.
     */
    double calculateAverageRating(int studentId);

    /**
     * Retrieves ranking summaries for all students who have received ratings.
     */
    List<StudentRatingSummary> findAllStudentRatings();

    /**
     * Finds rating by feedback ID.
     */
    Optional<RatingFeedback> findById(int feedbackId);
}
