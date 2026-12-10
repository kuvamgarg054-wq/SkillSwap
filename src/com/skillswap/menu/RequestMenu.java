package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import com.skillswap.exception.RequestException;
import com.skillswap.exception.ValidationException;
import com.skillswap.model.LearningRequest;
import com.skillswap.model.Student;
import com.skillswap.service.AuthService;
import com.skillswap.service.LearningRequestService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Learning Requests Menu UI
 * Author: Khushi
 * Description: Console UI for sending exchange requests, viewing inbox/outbox,
 *              and processing accepts/rejects using Collections Queue.
 */

public class RequestMenu {

    private final AuthService authService;
    private final LearningRequestService requestService;

    public RequestMenu(AuthService authService, LearningRequestService requestService) {
        this.authService = authService;
        this.requestService = requestService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("LEARNING REQUESTS MANAGEMENT");
            System.out.println("1. Send a New Learning Request to a Peer");
            System.out.println("2. View Received Requests (Inbox - Queue Order)");
            System.out.println("3. Accept a Pending Request");
            System.out.println("4. Reject a Pending Request");
            System.out.println("5. View Sent Requests (Outbox)");
            System.out.println("6. Cancel a Sent Pending Request");
            System.out.println("7. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-7): ", 1, 7);
            switch (choice) {
                case 1 -> sendRequest();
                case 2 -> viewInboxQueue();
                case 3 -> handleAccept();
                case 4 -> handleReject();
                case 5 -> viewOutbox();
                case 6 -> handleCancel();
                case 7 -> back = true;
            }
        }
    }

    private void sendRequest() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("SEND LEARNING REQUEST");

        int targetStudentId = InputReader.readInt("Enter Target Student's ID: ", 1, 10000);
        int skillId = InputReader.readInt("Enter Skill ID you want to learn: ", 1, 10000);
        String message = InputReader.readString("Enter a message explaining your learning goals / swap offer: ");

        try {
            LearningRequest req = requestService.sendRequest(current.getUserId(), targetStudentId, skillId, message);
            ConsoleFormatter.printSuccess("Learning request sent successfully! Request ID: #" + req.getRequestId());
        } catch (RequestException | ValidationException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewInboxQueue() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("RECEIVED LEARNING REQUESTS (INBOX)");

        Queue<LearningRequest> queue = requestService.getReceivedRequestQueue(current.getUserId());
        if (queue.isEmpty()) {
            ConsoleFormatter.printInfo("Your inbox is empty. No pending learning requests.");
            return;
        }

        String[] headers = {"Req ID", "Sender Name", "Skill Requested", "Status", "Date", "Message"};
        List<String[]> rows = new ArrayList<>();
        for (LearningRequest r : queue) {
            rows.add(new String[]{
                    String.valueOf(r.getRequestId()),
                    r.getSenderName(),
                    r.getSkillName(),
                    r.getStatus().name(),
                    String.valueOf(r.getCreatedAt()),
                    r.getMessage()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void handleAccept() {
        Student current = authService.getCurrentStudent();
        viewInboxQueue();
        int reqId = InputReader.readInt("Enter Request ID to ACCEPT: ", 1, 100000);

        try {
            boolean ok = requestService.acceptRequest(reqId, current.getUserId());
            if (ok) {
                ConsoleFormatter.printSuccess("Request #" + reqId + " has been ACCEPTED! You can now schedule a study session.");
            }
        } catch (RequestException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void handleReject() {
        Student current = authService.getCurrentStudent();
        viewInboxQueue();
        int reqId = InputReader.readInt("Enter Request ID to REJECT: ", 1, 100000);

        try {
            boolean ok = requestService.rejectRequest(reqId, current.getUserId());
            if (ok) {
                ConsoleFormatter.printSuccess("Request #" + reqId + " has been REJECTED.");
            }
        } catch (RequestException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }

    private void viewOutbox() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("SENT LEARNING REQUESTS (OUTBOX)");

        List<LearningRequest> list = requestService.getSentRequests(current.getUserId());
        String[] headers = {"Req ID", "Recipient Name", "Skill Requested", "Status", "Date", "Message"};
        List<String[]> rows = new ArrayList<>();
        for (LearningRequest r : list) {
            rows.add(new String[]{
                    String.valueOf(r.getRequestId()),
                    r.getReceiverName(),
                    r.getSkillName(),
                    r.getStatus().name(),
                    String.valueOf(r.getCreatedAt()),
                    r.getMessage()
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void handleCancel() {
        Student current = authService.getCurrentStudent();
        viewOutbox();
        int reqId = InputReader.readInt("Enter Request ID to CANCEL: ", 1, 100000);

        try {
            boolean ok = requestService.cancelSentRequest(reqId, current.getUserId());
            if (ok) {
                ConsoleFormatter.printSuccess("Request #" + reqId + " cancelled successfully.");
            }
        } catch (RequestException e) {
            ConsoleFormatter.printError(e.getMessage());
        }
    }
}
