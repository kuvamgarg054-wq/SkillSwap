package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.skillswap.dao.RatingFeedbackDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.RatingFeedback;
import com.skillswap.model.StudentRatingSummary;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Ratings & Feedback DAO Implementation
 * Author: Purva
 * Description: JDBC operations for submitting ratings and computing student review metrics.
 */
public class RatingFeedbackDAOImpl implements RatingFeedbackDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public int createRating(RatingFeedback rating) {
        String sql = "INSERT INTO ratings_feedback (session_id, reviewer_student_id, reviewee_student_id, rating_stars, comments) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, rating.getSessionId());
            stmt.setInt(2, rating.getReviewerStudentId());
            stmt.setInt(3, rating.getRevieweeStudentId());
            stmt.setInt(4, rating.getRatingStars());
            stmt.setString(5, rating.getComments());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    rating.setFeedbackId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error recording feedback: " + e.getMessage(), e);
        }
        return 0;
    }

    @Override
    public boolean hasReviewedSession(int sessionId, int reviewerStudentId) {
        String sql = "SELECT 1 FROM ratings_feedback WHERE session_id = ? AND reviewer_student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sessionId);
            stmt.setInt(2, reviewerStudentId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking existing session review: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RatingFeedback> findReviewsReceivedByStudent(int revieweeStudentId) {
        List<RatingFeedback> list = new ArrayList<>();
        String sql = "SELECT rf.feedback_id, rf.session_id, rf.reviewer_student_id, u1.full_name AS reviewer_name, " +
                     "rf.reviewee_student_id, u2.full_name AS reviewee_name, " +
                     "rf.rating_stars, rf.comments, rf.created_at " +
                     "FROM ratings_feedback rf " +
                     "INNER JOIN users u1 ON rf.reviewer_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON rf.reviewee_student_id = u2.user_id " +
                     "WHERE rf.reviewee_student_id = ? ORDER BY rf.created_at DESC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, revieweeStudentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new RatingFeedback(
                            rs.getInt("feedback_id"),
                            rs.getInt("session_id"),
                            rs.getInt("reviewer_student_id"),
                            rs.getString("reviewer_name"),
                            rs.getInt("reviewee_student_id"),
                            rs.getString("reviewee_name"),
                            rs.getInt("rating_stars"),
                            rs.getString("comments"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving reviews for student: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public double calculateAverageRating(int studentId) {
        String sql = "SELECT AVG(rating_stars) AS avg_rating FROM ratings_feedback WHERE reviewee_student_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double avg = rs.getDouble("avg_rating");
                    return rs.wasNull() ? 0.0 : avg;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error computing average rating: " + e.getMessage(), e);
        }
        return 0.0;
    }

    @Override
    public List<StudentRatingSummary> findAllStudentRatings() {
        List<StudentRatingSummary> list = new ArrayList<>();
        String sql = "SELECT s.student_id, u.full_name, s.department, " +
                     "COALESCE(AVG(rf.rating_stars), 0.0) AS avg_stars, " +
                     "COUNT(rf.feedback_id) AS total_reviews " +
                     "FROM students s " +
                     "INNER JOIN users u ON s.student_id = u.user_id " +
                     "LEFT JOIN ratings_feedback rf ON s.student_id = rf.reviewee_student_id " +
                     "GROUP BY s.student_id, u.full_name, s.department " +
                     "ORDER BY avg_stars DESC, total_reviews DESC";
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new StudentRatingSummary(
                        rs.getInt("student_id"),
                        rs.getString("full_name"),
                        rs.getString("department"),
                        rs.getDouble("avg_stars"),
                        rs.getInt("total_reviews")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error querying student ranking summaries: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<RatingFeedback> findById(int feedbackId) {
        String sql = "SELECT rf.feedback_id, rf.session_id, rf.reviewer_student_id, u1.full_name AS reviewer_name, " +
                     "rf.reviewee_student_id, u2.full_name AS reviewee_name, " +
                     "rf.rating_stars, rf.comments, rf.created_at " +
                     "FROM ratings_feedback rf " +
                     "INNER JOIN users u1 ON rf.reviewer_student_id = u1.user_id " +
                     "INNER JOIN users u2 ON rf.reviewee_student_id = u2.user_id " +
                     "WHERE rf.feedback_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, feedbackId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new RatingFeedback(
                            rs.getInt("feedback_id"),
                            rs.getInt("session_id"),
                            rs.getInt("reviewer_student_id"),
                            rs.getString("reviewer_name"),
                            rs.getInt("reviewee_student_id"),
                            rs.getString("reviewee_name"),
                            rs.getInt("rating_stars"),
                            rs.getString("comments"),
                            rs.getTimestamp("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error fetching feedback by ID: " + e.getMessage(), e);
        }
        return Optional.empty();
    }
}
