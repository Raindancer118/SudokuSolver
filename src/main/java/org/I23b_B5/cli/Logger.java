package org.I23b_B5.cli;

public class Logger {

    private static boolean debugMode = true;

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

    public static void setDebugMode(boolean debugMode) {
        Logger.debugMode = debugMode;
    }
}
