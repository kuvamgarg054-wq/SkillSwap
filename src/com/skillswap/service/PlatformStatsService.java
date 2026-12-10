package com.skillswap.service;

import java.util.List;
import java.util.Map;
import com.skillswap.dao.PlatformStatsDAO;
import com.skillswap.dao.RatingFeedbackDAO;
import com.skillswap.dao.impl.PlatformStatsDAOImpl;
import com.skillswap.dao.impl.RatingFeedbackDAOImpl;
import com.skillswap.model.PlatformStatistics;
import com.skillswap.model.StudentRatingSummary;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Statistics Service
 * Author: Purva
 * Description: Compiles comprehensive platform and student-level statistics.
 *              Demonstrates sequential & parallel streams (Syllabus Lecture 14).
 */
public class PlatformStatsService {

    private final PlatformStatsDAO statsDAO;
    private final RatingFeedbackDAO ratingDAO;

    public PlatformStatsService() {
        this.statsDAO = new PlatformStatsDAOImpl();
        this.ratingDAO = new RatingFeedbackDAOImpl();
    }

    public PlatformStatsService(PlatformStatsDAO statsDAO, RatingFeedbackDAO ratingDAO) {
        this.statsDAO = statsDAO;
        this.ratingDAO = ratingDAO;
    }

    /**
     * Calculates overall platform summary statistics.
     */
    public PlatformStatistics getPlatformStatistics() {
        return statsDAO.calculatePlatformStatistics();
    }

    /**
     * Demonstrates parallelStream() from Java Syllabus Lecture 14 to compute
     * the aggregate sum of all reviews across ranked students.
     */
    public int computeTotalReviewCountParallel() {
        List<StudentRatingSummary> summaries = ratingDAO.findAllStudentRatings();
        // Parallel stream demonstration on CPU-bound calculation
        return summaries.parallelStream()
                .mapToInt(StudentRatingSummary::getTotalReviews)
                .sum();
    }

    /**
     * Computes median rating score across reviewed students using Stream API.
     */
    public double computePlatformMedianRating() {
        List<StudentRatingSummary> reviewed = ratingDAO.findAllStudentRatings().stream()
                .filter(s -> s.getTotalReviews() > 0)
                .sorted()
                .toList();

        if (reviewed.isEmpty()) return 0.0;
        int size = reviewed.size();
        if (size % 2 == 1) {
            return reviewed.get(size / 2).getAverageRating();
        } else {
            return (reviewed.get((size / 2) - 1).getAverageRating() + reviewed.get(size / 2).getAverageRating()) / 2.0;
        }
    }
}
