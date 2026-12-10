package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.skillswap.model.PlatformStatistics;
import com.skillswap.model.StudentRatingSummary;
import com.skillswap.service.PlatformStatsService;
import com.skillswap.service.StudentRankingService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Top-Rated Students & Platform Statistics Menu UI
 * Author: Purva
 * Description: Console UI presenting top-rated student rankings and platform-wide metrics.
 */
public class StatisticsMenu {

    private final StudentRankingService rankingService;
    private final PlatformStatsService statsService;

    public StatisticsMenu(StudentRankingService rankingService, PlatformStatsService statsService) {
        this.rankingService = rankingService;
        this.statsService = statsService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("LEADERBOARD & PLATFORM STATISTICS");
            System.out.println("1. Top-Rated Students Leaderboard (All Departments)");
            System.out.println("2. Top-Rated Students Filtered by Department");
            System.out.println("3. Platform-Wide Key Performance Statistics");
            System.out.println("4. Run Parallel Stream Benchmark Analysis (Syllabus Lecture 14)");
            System.out.println("5. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-5): ", 1, 5);
            switch (choice) {
                case 1 -> showOverallLeaderboard();
                case 2 -> showDepartmentLeaderboard();
                case 3 -> showPlatformStats();
                case 4 -> runParallelStreamDemo();
                case 5 -> back = true;
            }
        }
    }

    private void showOverallLeaderboard() {
        ConsoleFormatter.printSectionHeader("TOP-RATED STUDENTS LEADERBOARD");
        List<StudentRatingSummary> top = rankingService.getTopRatedStudents(10);

        String[] headers = {"Rank", "Student Name", "Department", "Average Rating", "Total Reviews"};
        List<String[]> rows = new ArrayList<>();
        int rank = 1;
        for (StudentRatingSummary s : top) {
            rows.add(new String[]{
                    "#" + (rank++),
                    s.getFullName(),
                    s.getDepartment(),
                    String.format("★ %.2f", s.getAverageRating()),
                    String.valueOf(s.getTotalReviews())
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void showDepartmentLeaderboard() {
        String dept = InputReader.readString("Enter department name (e.g. Computer Science): ");
        ConsoleFormatter.printSectionHeader("TOP-RATED IN " + dept.toUpperCase());

        List<StudentRatingSummary> list = rankingService.getTopRatedByDepartment(dept, 10);
        String[] headers = {"Rank", "Student Name", "Department", "Average Rating", "Total Reviews"};
        List<String[]> rows = new ArrayList<>();
        int rank = 1;
        for (StudentRatingSummary s : list) {
            rows.add(new String[]{
                    "#" + (rank++),
                    s.getFullName(),
                    s.getDepartment(),
                    String.format("★ %.2f", s.getAverageRating()),
                    String.valueOf(s.getTotalReviews())
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void showPlatformStats() {
        ConsoleFormatter.printSectionHeader("SKILLSWAP PLATFORM STATISTICS DASHBOARD");
        PlatformStatistics stats = statsService.getPlatformStatistics();

        System.out.printf("%-35s: %d%n", "Total Registered Students", stats.getTotalStudents());
        System.out.printf("%-35s: %d%n", "Master Skills in Catalog", stats.getTotalSkills());
        System.out.printf("%-35s: %d%n", "Total Learning Requests Sent", stats.getTotalRequests());
        System.out.printf("%-35s: %d%n", "Total Study Sessions Scheduled", stats.getTotalSessions());
        System.out.printf("%-35s: %d%n", "Completed Study Sessions", stats.getTotalCompletedSessions());
        System.out.printf("%-35s: %d%n", "Total Peer Ratings Submitted", stats.getTotalRatings());
        System.out.printf("%-35s: ★ %.2f / 5.00%n", "Overall Platform Average Rating", stats.getPlatformAverageRating());
        System.out.printf("%-35s: ★ %.2f / 5.00%n", "Platform Median Rating", statsService.computePlatformMedianRating());

        ConsoleFormatter.printSectionHeader("STUDENTS DISTRIBUTION BY DEPARTMENT");
        for (Map.Entry<String, Integer> entry : stats.getDepartmentDistribution().entrySet()) {
            System.out.printf("• %-25s : %d student(s)%n", entry.getKey(), entry.getValue());
        }
        ConsoleFormatter.printDivider();
    }

    private void runParallelStreamDemo() {
        ConsoleFormatter.printSectionHeader("PARALLEL STREAM DEMONSTRATION (Syllabus Lecture 14)");
        System.out.println("Executing parallel stream computation across student rating summaries...");

        long startTime = System.nanoTime();
        int parallelReviews = statsService.computeTotalReviewCountParallel();
        long elapsedNanos = System.nanoTime() - startTime;

        ConsoleFormatter.printSuccess("Calculated total review count via parallelStream(): " + parallelReviews);
        System.out.printf("Execution duration: %.3f ms%n", elapsedNanos / 1_000_000.0);
        ConsoleFormatter.printInfo("Demonstrates multi-core parallel stream aggregation without race conditions.");
    }
}
