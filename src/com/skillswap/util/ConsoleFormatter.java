package com.skillswap.util;

import java.util.List;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Console Display & Formatting Utilities
 * Author: Purva
 * Description: Provides reusable, aesthetically structured console formatting helpers,
 *              headers, tables, and borders using StringBuilder and String formatting.
 */
public class ConsoleFormatter {

    // ANSI Colors for console presentation (gracefully handled on all platforms)
    public static final String RESET = "\u001B[0m";
    public static final String CYAN = "\u001B[36m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String RED = "\u001B[31m";
    public static final String BLUE = "\u001B[34m";
    public static final String BOLD = "\u001B[1m";

    private ConsoleFormatter() {}

    /**
     * Prints a stylized main banner.
     */
    public static void printBanner(String title) {
        int width = 72;
        StringBuilder sb = new StringBuilder();
        sb.append(CYAN).append("=".repeat(width)).append(RESET).append("\n");
        int padding = (width - title.length() - 4) / 2;
        sb.append(CYAN).append("||").append(" ".repeat(Math.max(0, padding)));
        sb.append(BOLD).append(title).append(RESET).append(CYAN);
        sb.append(" ".repeat(Math.max(0, width - padding - title.length() - 4))).append("||").append(RESET).append("\n");
        sb.append(CYAN).append("=".repeat(width)).append(RESET);
        System.out.println(sb.toString());
    }

    /**
     * Prints a section sub-header.
     */
    public static void printSectionHeader(String sectionTitle) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n").append(BLUE).append("--- [ ").append(BOLD).append(sectionTitle).append(RESET)
          .append(BLUE).append(" ] ").append("-".repeat(Math.max(4, 60 - sectionTitle.length()))).append(RESET);
        System.out.println(sb.toString());
    }

    /**
     * Prints a success alert message.
     */
    public static void printSuccess(String message) {
        System.out.println(GREEN + "✔ SUCCESS: " + message + RESET);
    }

    /**
     * Prints an error alert message.
     */
    public static void printError(String message) {
        System.out.println(RED + "✖ ERROR: " + message + RESET);
    }

    /**
     * Prints an informational note.
     */
    public static void printInfo(String message) {
        System.out.println(YELLOW + "ℹ NOTE: " + message + RESET);
    }

    /**
     * Prints a clean horizontal separator.
     */
    public static void printDivider() {
        System.out.println("------------------------------------------------------------------------");
    }

    /**
     * Formats a tabular view from rows of strings using StringBuilder.
     */
    public static void printTable(String[] headers, List<String[]> rows) {
        if (headers == null || headers.length == 0) return;

        int cols = headers.length;
        int[] colWidths = new int[cols];

        for (int i = 0; i < cols; i++) {
            colWidths[i] = headers[i].length();
        }

        for (String[] row : rows) {
            for (int i = 0; i < cols && i < row.length; i++) {
                if (row[i] != null && row[i].length() > colWidths[i]) {
                    colWidths[i] = Math.min(row[i].length(), 35); // Cap column width
                }
            }
        }

        StringBuilder line = new StringBuilder("+");
        for (int w : colWidths) {
            line.append("-".repeat(w + 2)).append("+");
        }
        String separator = line.toString();

        System.out.println(separator);
        StringBuilder headerRow = new StringBuilder("|");
        for (int i = 0; i < cols; i++) {
            headerRow.append(String.format(" %-" + colWidths[i] + "s |", headers[i]));
        }
        System.out.println(BOLD + headerRow.toString() + RESET);
        System.out.println(separator);

        if (rows.isEmpty()) {
            System.out.println("| " + String.format("%-" + (separator.length() - 4) + "s", "No records found.") + " |");
            System.out.println(separator);
            return;
        }

        for (String[] row : rows) {
            StringBuilder dataRow = new StringBuilder("|");
            for (int i = 0; i < cols; i++) {
                String val = (i < row.length && row[i] != null) ? row[i] : "";
                if (val.length() > colWidths[i]) {
                    val = val.substring(0, colWidths[i] - 3) + "...";
                }
                dataRow.append(String.format(" %-" + colWidths[i] + "s |", val));
            }
            System.out.println(dataRow.toString());
        }
        System.out.println(separator);
    }
}
