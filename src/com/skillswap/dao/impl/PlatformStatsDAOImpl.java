package com.skillswap.dao.impl;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import com.skillswap.dao.PlatformStatsDAO;
import com.skillswap.exception.DatabaseException;
import com.skillswap.model.PlatformStatistics;
import com.skillswap.util.DBConnectionManager;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Student Statistics DAO Implementation
 * Author: Purva
 * Description: JDBC operations compiling aggregate statistics across students, skills,
 *              requests, sessions, and ratings. Uses LinkedHashMap for department distribution.
 */
public class PlatformStatsDAOImpl implements PlatformStatsDAO {

    private final DBConnectionManager dbManager = DBConnectionManager.getInstance();

    @Override
    public PlatformStatistics calculatePlatformStatistics() {
        int totalStudents = 0;
        int totalSkills = 0;
        int totalRequests = 0;
        int totalSessions = 0;
        int totalCompletedSessions = 0;
        int totalRatings = 0;
        double platformAvgRating = 0.0;
        Map<String, Integer> deptCounts = new LinkedHashMap<>();

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {

            // Total Students
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
                if (rs.next()) totalStudents = rs.getInt(1);
            }

            // Total Skills catalog
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM skills")) {
                if (rs.next()) totalSkills = rs.getInt(1);
            }

            // Total Learning Requests
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM learning_requests")) {
                if (rs.next()) totalRequests = rs.getInt(1);
            }

            // Total Study Sessions
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM study_sessions")) {
                if (rs.next()) totalSessions = rs.getInt(1);
            }

            // Total Completed Sessions
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM study_sessions WHERE status = 'COMPLETED'")) {
                if (rs.next()) totalCompletedSessions = rs.getInt(1);
            }

            // Total Ratings and platform-wide average rating
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*), COALESCE(AVG(rating_stars), 0.0) FROM ratings_feedback")) {
                if (rs.next()) {
                    totalRatings = rs.getInt(1);
                    platformAvgRating = rs.getDouble(2);
                }
            }

            // Department distribution
            try (ResultSet rs = stmt.executeQuery("SELECT department, COUNT(*) AS count FROM students GROUP BY department ORDER BY count DESC")) {
                while (rs.next()) {
                    deptCounts.put(rs.getString("department"), rs.getInt("count"));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Error gathering platform statistics: " + e.getMessage(), e);
        }

        return new PlatformStatistics(
                totalStudents, totalSkills, totalRequests, totalSessions,
                totalCompletedSessions, totalRatings, platformAvgRating, deptCounts
        );
    }
}
