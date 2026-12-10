package com.skillswap.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import com.skillswap.dao.RatingFeedbackDAO;
import com.skillswap.dao.impl.RatingFeedbackDAOImpl;
import com.skillswap.model.StudentRatingSummary;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Top-Rated Students Leaderboard
 * Author: Purva
 * Description: Ranks students by average rating score and review volume.
 *              Demonstrates:
 *              - Stream API pipeline: filter(), sorted(), limit(), collect()
 *              - Natural Comparable ordering vs custom Comparator ordering
 *              - Leaderboard presentation logic
 */
public class StudentRankingService {

    private final RatingFeedbackDAO ratingDAO;

    public StudentRankingService() {
        this.ratingDAO = new RatingFeedbackDAOImpl();
    }

    public StudentRankingService(RatingFeedbackDAO ratingDAO) {
        this.ratingDAO = ratingDAO;
    }

    /**
     * Returns top-ranked students sorted by rating score descending using Stream API.
     */
    public List<StudentRatingSummary> getTopRatedStudents(int limit) {
        List<StudentRatingSummary> all = ratingDAO.findAllStudentRatings();

        // Using Stream API with Comparator to rank top students
        return all.stream()
                .filter(s -> s.getTotalReviews() > 0) // Only include students with received reviews
                .sorted()                             // Natural Comparable ordering (descending avg rating)
                .limit(limit > 0 ? limit : 10)
                .collect(Collectors.toList());
    }

    /**
     * Returns top students filtered by academic department.
     */
    public List<StudentRatingSummary> getTopRatedByDepartment(String department, int limit) {
        List<StudentRatingSummary> all = ratingDAO.findAllStudentRatings();

        return all.stream()
                .filter(s -> s.getDepartment().equalsIgnoreCase(department.trim()))
                .filter(s -> s.getTotalReviews() > 0)
                .sorted(Comparator.comparingDouble(StudentRatingSummary::getAverageRating).reversed()
                        .thenComparingInt(StudentRatingSummary::getTotalReviews).reversed())
                .limit(limit > 0 ? limit : 10)
                .collect(Collectors.toList());
    }
}
