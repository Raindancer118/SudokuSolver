package org.I23b_B5.cli;

import java.io.PrintStream;

public class Logger {

    private static boolean debugMode = true;
    private static boolean logRuleCalls = true;
    private static boolean logMethodCalls = true;
    private static final String LIGHT_BLUE = "\u001B[94m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String RESET = "\u001B[0m";

    public static void log(String message) {
        if (!debugMode) return;
        System.out.println("[LOG] " + message);
    }

    public static void error(String message) {
        System.err.println("[ERROR] " + message);
    }

    public static void info(String message) {
        if (!debugMode) return;
        System.out.println("[INFO] " + message);
    }

    public static void debug(String message) {
        if (!debugMode) return;
        System.out.println("[DEBUG] " + message);
    }

    public static void ruleCall(String message) {
        if (!logRuleCalls) return;
        System.out.println(LIGHT_BLUE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[RULE]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    public static void methodCall(String message) {
        if (!logMethodCalls) return;
        System.out.println(ORANGE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[METHOD]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    public static void setDebugMode(boolean debugMode) {
        Logger.debugMode = debugMode;
    }

    public static void printGrid(String raw) {
        if (!debugMode) return;
        PrintStream out = System.out;
        if (raw == null) {
            throw new IllegalArgumentException("Input is null");
        }
        String s = raw.replaceAll("\\s+", "");
        if (s.length() != 81) {
            throw new IllegalArgumentException("Expected length 81, got " + s.length());
        }
        if (!s.matches("[0-9]{81}")) {
            throw new IllegalArgumentException("Only digits 0-9 are allowed");
        }
        for (int r = 0; r < 9; r++) {
            if (r > 0 && r % 3 == 0) {
                out.println("------+-------+------");
            }
            StringBuilder line = new StringBuilder(20);
            for (int c = 0; c < 9; c++) {
                if (c > 0 && c % 3 == 0) line.append(" | ");
                char ch = s.charAt(r * 9 + c);
                line.append(ch == '0' ? '0' : ch);
                if (c % 3 != 2) line.append(' ');
            }
            out.println(line);
        }
    }

    public static void printInvalidGrid(String raw) {
        if (!debugMode) return;
        PrintStream out = System.out;
        if (raw == null) {
            throw new IllegalArgumentException("Input is null");
        }
        String s = raw.replaceAll("\\s+", "");
        if (s.length() != 81) {
            throw new IllegalArgumentException("Expected length 81, got " + s.length());
        }
        if (!s.matches("[0-9]{81}")) {
            throw new IllegalArgumentException("Only digits 0-9 are allowed");
        }
        for (int r = 0; r < 9; r++) {
            if (r > 0 && r % 3 == 0) {
                out.println("------+-------+------");
            }
            StringBuilder line = new StringBuilder(20);
            for (int c = 0; c < 9; c++) {
                if (c > 0 && c % 3 == 0) line.append(" | ");
                char ch = s.charAt(r * 9 + c);
                line.append(ch == '0' ? '0' : ch);
                if (c % 3 != 2) line.append(' ');
            }
            out.println(line);
        }
    }
}
