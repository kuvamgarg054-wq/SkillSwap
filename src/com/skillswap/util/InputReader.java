package com.skillswap.util;

import java.util.Scanner;

/**
 * SkillSwap – Student Skill Exchange Platform
 * Module: Console Input Handling & Exception Prevention
 * Author: Kuvam & Purva
 * Description: Wrapper around java.util.Scanner providing safe input parsing,
 *              preventing InputMismatchException and handling invalid user input loops.
 */
public class InputReader {

    private static final Scanner SCANNER = new Scanner(System.in);

    private InputReader() {}

    /**
     * Reads a trimmed, non-empty line of text.
     */
    public static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            if (input != null && !input.trim().isEmpty()) {
                return input.trim();
            }
            ConsoleFormatter.printError("Input cannot be blank. Please try again.");
        }
    }

    /**
     * Reads an optional string line (allows blank/empty).
     */
    public static String readOptionalString(String prompt, String defaultValue) {
        System.out.print(prompt + (defaultValue != null ? " [" + defaultValue + "]: " : ": "));
        String input = SCANNER.nextLine();
        if (input == null || input.trim().isEmpty()) {
            return defaultValue;
        }
        return input.trim();
    }

    /**
     * Reads a valid integer with range checks.
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            try {
                int value = Integer.parseInt(input.trim());
                if (value >= min && value <= max) {
                    return value;
                }
                ConsoleFormatter.printError("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleFormatter.printError("Invalid number format. Please enter an integer.");
            }
        }
    }

    /**
     * Reads a valid double with range checks.
     */
    public static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            try {
                double value = Double.parseDouble(input.trim());
                if (value >= min && value <= max) {
                    return value;
                }
                ConsoleFormatter.printError("Please enter a decimal number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleFormatter.printError("Invalid decimal format. Please enter a valid number.");
            }
        }
    }

    /**
     * Reads a Yes/No boolean response.
     */
    public static boolean readBoolean(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String input = SCANNER.nextLine();
            if (input != null) {
                String trimmed = input.trim().toLowerCase();
                if (trimmed.equals("y") || trimmed.equals("yes")) return true;
                if (trimmed.equals("n") || trimmed.equals("no")) return false;
            }
            ConsoleFormatter.printError("Please enter 'y' for yes or 'n' for no.");
        }
    }
}
