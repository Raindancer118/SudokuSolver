package org.I23b_B5.cli;

/**
 * Logger class for logging messages with different severity levels.
 * Supports standard logs, info, error, and debug messages.
 * Debug messages are color-coded in blue for better visibility.
 * Also, allows enabling/disabling debug mode and logging.
 */

public class Logger {

    private static boolean debugMode = true;
    private static boolean doLogs = true;
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_RESET = "\u001B[0m";

    /**
     * Logs a standard message.
     * @param message
     */
    public static void log(String message) {
        if (!doLogs) return;
        System.out.println("[LOG] " + message);
    }

    /**
     * Logs an error message to standard error.
     * @param message
     */
    public static void error(String message) {
        System.err.println("[ERROR] " + message);
    }

    /**
     * Logs an informational message, if doLogs is true.
     * @param message
     */
    public static void info(String message) {
        if (!doLogs) return;
        System.out.println("[INFO] " + message);
    }

    /**
     * Logs a debug message if debug mode is enabled.
     * @param message
     */
    public static void debug(String message) {
        if (!debugMode) return;
        System.out.println(ANSI_BLUE + "[DEBUG] " + message + ANSI_RESET);
    }

    /**
     * allows setting the debug mode from other classes.
     * @param debugMode
     */
    public static void setDebugMode(boolean debugMode) {
        Logger.debugMode = debugMode;
    }

    /**
     * allows setting the doLogs flag from other classes.
     * @param doLogs
     */
    public static void setDoLogs(boolean doLogs) {
        Logger.doLogs = doLogs;
    }
}
