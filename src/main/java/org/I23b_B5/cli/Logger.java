package org.I23b_B5.cli;

public class Logger {

    private static boolean debugMode = true;
    private static boolean doLogs = true;
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_RESET = "\u001B[0m";

    public static void log(String message) {
        if (!doLogs) return;
        System.out.println("[LOG] " + message);
    }

    public static void error(String message) {
        System.err.println("[ERROR] " + message);
    }

    public static void info(String message) {
        if (!doLogs) return;
        System.out.println("[INFO] " + message);
    }

    public static void debug(String message) {
        if (!debugMode) return;
        System.out.println(ANSI_BLUE + "[DEBUG] " + message + ANSI_RESET);
    }

    public static void setDebugMode(boolean debugMode) {
        Logger.debugMode = debugMode;
    }

    public static void setDoLogs(boolean doLogs) {
        Logger.doLogs = doLogs;
    }
}
