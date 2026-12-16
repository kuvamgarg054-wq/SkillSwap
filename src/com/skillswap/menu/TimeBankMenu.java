package com.skillswap.menu;

import java.util.ArrayList;
import java.util.List;
import com.skillswap.model.Student;
import com.skillswap.model.TimeTransaction;
import com.skillswap.model.TimeWallet;
import com.skillswap.service.AuthService;
import com.skillswap.service.TimeBankService;
import com.skillswap.util.ConsoleFormatter;
import com.skillswap.util.InputReader;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Skill Swap Time Banking Menu UI
 * Author: Khushi
 * Description: Console UI for viewing time-credit balances, earned/spent summaries,
 *              and full time-banking transaction ledger.
 */
public class TimeBankMenu {

    private final AuthService authService;
    private final TimeBankService timeBankService;

    public TimeBankMenu(AuthService authService, TimeBankService timeBankService) {
        this.authService = authService;
        this.timeBankService = timeBankService;
    }

    public void displayMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.printSectionHeader("SKILL SWAP TIME BANKING");
            System.out.println("1. View My Time-Credit Wallet Balance");
            System.out.println("2. View My Credit Transaction History");
            System.out.println("3. Time-Banking Rules & Credit Calculator");
            System.out.println("4. Back to Main Dashboard");
            ConsoleFormatter.printDivider();

            int choice = InputReader.readInt("Select option (1-4): ", 1, 4);
            switch (choice) {
                case 1 -> showWallet();
                case 2 -> showTransactions();
                case 3 -> showCalculator();
                case 4 -> back = true;
            }
        }
    }

    private void showWallet() {
        Student current = authService.getCurrentStudent();
        TimeWallet wallet = timeBankService.getWallet(current.getUserId());
        ConsoleFormatter.printSectionHeader("MY TIME-CREDIT WALLET");
        System.out.printf("%-25s: %.2f Credits%n", "Current Balance", wallet.getBalanceCredits());
        System.out.printf("%-25s: +%.2f Credits%n", "Total Earned (Teaching)", wallet.getTotalEarned());
        System.out.printf("%-25s: -%.2f Credits%n", "Total Spent (Learning)", wallet.getTotalSpent());
        System.out.printf("%-25s: %s%n", "Last Updated", wallet.getUpdatedAt());
        ConsoleFormatter.printDivider();
    }

    private void showTransactions() {
        Student current = authService.getCurrentStudent();
        ConsoleFormatter.printSectionHeader("TIME-BANK TRANSACTION LEDGER");
        List<TimeTransaction> txs = timeBankService.getTransactionHistory(current.getUserId());

        String[] headers = {"Tx ID", "Type", "From", "To", "Credits", "Description", "Date"};
        List<String[]> rows = new ArrayList<>();
        for (TimeTransaction t : txs) {
            rows.add(new String[]{
                    String.valueOf(t.getTransactionId()),
                    t.getTransactionType().name(),
                    t.getFromStudentName(),
                    t.getToStudentName(),
                    String.format("%.2f", t.getCredits()),
                    t.getDescription(),
                    String.valueOf(t.getCreatedAt())
            });
        }
        ConsoleFormatter.printTable(headers, rows);
    }

    private void showCalculator() {
        ConsoleFormatter.printSectionHeader("TIME-BANKING RULES & ESTIMATOR");
        System.out.println("• Every new student receives 5.00 starter time credits.");
        System.out.println("• Teaching rate: 1.00 credit earned per 60 minutes (e.g., 45 mins = 0.75 credits).");
        System.out.println("• Hosting a Group Session awards +0.50 credits per attended learner.");
        System.out.println("• Insufficient balance prevents invalid learning transfers.\n");

        int mins = InputReader.readInt("Enter sample session duration in minutes (15-240): ", 15, 240);
        double credits = timeBankService.calculateCreditsForDuration(mins);
        ConsoleFormatter.printInfo(mins + " minutes equals " + String.format("%.2f", credits) + " time credit(s).");
    }
}
