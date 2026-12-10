package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import com.skillswap.exception.InvalidRatingException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.RatingFeedback;
import com.skillswap.model.Student;
import com.skillswap.model.StudySession;
import com.skillswap.service.AuthService;
import com.skillswap.service.RatingService;
import com.skillswap.service.StudySessionService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Ratings & Feedback Menu UI
 * Author: Purva
 * Description: Console UI for submitting ratings for completed sessions
 *              and viewing peer reviews received by students.
 */
public class RatingMenu {

    private final AuthService authService;
    private final RatingService ratingService;
    private final StudySessionService sessionService;

    public RatingMenu(AuthService authService, RatingService ratingService, StudySessionService sessionService) {
        this.authService = authService;
        this.ratingService = ratingService;
        this.sessionService = sessionService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("RATINGS & PEER FEEDBACK");
            System.out.println("1. Rate a Completed Study Session");
            System.out.println("2. View Reviews Received by Me");
            System.out.println("3. Look up Reviews Received by Another Student");
            System.out.println("4. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-4): ", 1, 4);
            switch (choice) {
                case 1 -> rateCompletedSession();
                case 2 -> viewMyReviews();
                case 3 -> viewPeerReviews();
                case 4 -> back = true;
            }
        }
    }

    private void rateCompletedSession() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("RATE A COMPLETED STUDY SESSION");

        // Display completed sessions to help student choose
        List<StudySession> completed = sessionService.getAllSessionsForStudent(current.getUserId()).stream()
                .filter(s -> s.getStatus().name().equals("COMPLETED"))
                .toList();

        if (completed.isEmpty()) {
            ConsoleFormatter.printInfo("You have no completed sessions available for rating.");
            return;
        }

        System.out.println("Eligible completed sessions:");
        for (StudySession s : completed) {
            System.out.printf("• Session #%d: Teacher='%s', Learner='%s', Skill='%s'%n",
                    s.getSessionId(), s.getTeacherName(), s.getLearnerName(), s.getSkillName());
        }

        int sessionId = InputReader.readInt("\nEnter Session ID to rate: ", 1, 100000);
        int stars = InputReader.readInt("Enter Rating Stars (1 = Poor, 5 = Excellent): ", 1, 5);
        String comments = InputReader.readString("Enter constructive feedback comments: ");

        try {
            RatingFeedback feedback = ratingService.submitFeedback(sessionId, current.getUserId(), stars, comments);
            ConsoleFormatter.printSuccess("Feedback recorded successfully! Thank you for supporting the SkillSwap community.");
        } catch (InvalidRatingException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewMyReviews() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("REVIEWS & TESTIMONIALS RECEIVED BY ME");

        double avg = ratingService.getAverageRating(current.getUserId());
        List<RatingFeedback> reviews = ratingService.getStudentReviews(current.getUserId());

        System.out.printf("Average Rating: ★ %.2f / 5.00 (%d reviews)%n%n", avg, reviews.size());
        renderReviewsTable(reviews);
    }

    private void viewPeerReviews() {
        int peerId = InputReader.readInt("Enter Student ID to inspect reviews: ", 1, 10000);
        double avg = ratingService.getAverageRating(peerId);
        List<RatingFeedback> reviews = ratingService.getStudentReviews(peerId);

        ConsoleFormatter.printSectionHeader("REVIEWS FOR STUDENT #" + peerId);
        System.out.printf("Average Rating: ★ %.2f / 5.00 (%d reviews)%n%n", avg, reviews.size());
        renderReviewsTable(reviews);
    }

    private void renderReviewsTable(List<RatingFeedback> reviews) {
        String[] headers = {"Review ID", "Reviewed By", "Stars", "Date", "Comments"};
        List<String[]> rows = new ArrayList<>();
        for (RatingFeedback rf : reviews) {
            rows.add(new String[]{
                    String.valueOf(rf.getFeedbackId()),
                    rf.getReviewerName(),
                    "★".repeat(rf.getRatingStars()) + " (" + rf.getRatingStars() + "/5)",
                    String.valueOf(rf.getCreatedAt()),
                    rf.getComments()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }
}
