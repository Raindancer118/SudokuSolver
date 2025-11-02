package org.I23b_B5.cli;

import java.io.PrintStream;

/**
 * Kleine, statische Konsolen-Logging-Hilfsklasse.
 *
 * <p>Diese Klasse stellt einfache, statische Hilfsmethoden zum Schreiben
 * von Log-, Info-, Error- und Debug-Ausgaben bereit sowie spezielle Formate
 * für Regel- und Methodenaufrufe. Zusätzlich gibt es Konfigurationsflags
 * (statische Felder) und Setter-Methoden, mit denen das Ausgabe\-Verhalten
 * zur Laufzeit gesteuert werden kann.</p>
 *
 * Wichtige Hinweise:
 * <ul>
 *   <li>Ausgaben erfolgen standardmäßig auf {@link System#out} (Log/Info/Debug)
 *       oder {@link System#err} (Error).</li>
 *   <li>ANSI-Farbcodes werden verwendet, um bestimmte Blöcke hervorzuheben.
 *       In Terminals ohne ANSI-Unterstützung erscheinen diese Sequenzen als
 *       rohe Steuerzeichen.</li>
 *   <li>Die Setter für spezielle Log-Kategorien (z.\u00A0B. {@code setLogRuleCalls})
 *       schalten das jeweilige Logging nur, wenn {@link #debugMode} aktiviert ist.
 *       {@link #setDebugMode(boolean)} ist die zentrale Steuerung für Debug/Info/Log/printGrid.</li>
 *   <li>Die Klasse ist nicht synchronisiert. Wenn mehrere Threads gleichzeitig
 *       Flags verändern, kann es zu Race\-Conditions kommen.</li>
 *   <li>{@link #printGrid(String)} erwartet genau 81 Ziffern (0-9) nach Entfernen
 *       von Whitespace und meldet Fehler über {@link #error(String)}.</li>
 * </ul>
 */
public class Logger {

    /**
     * Globale Kontrolle für Debug/Info/Log-Ausgaben.
     * Wenn {@code false}, werden Ausgaben aus {@link #debug} und {@link #printGrid}
     * standardmäßig unterdrückt; die spezialisierten Log-Setter wirken nur, wenn
     * dieses Flag gesetzt ist.
     */
    private static boolean debugMode = false;

    /**
     * Wenn {@code true}, werden Regelaufrufe in {@link #ruleCall(String)} geloggt.
     */
    private static boolean logRuleCalls = false;

    /**
     * Wenn {@code true}, werden Methodenaufrufe in {@link #methodCall(String)} geloggt.
     */
    private static boolean logMethodCalls = false;

    /**
     * Wenn {@code true}, werden häufige Methodenaufrufe in {@link #frequentMethodCall(String)} geloggt.
     */
    private static boolean logFrequentMethodCalls = false;

    /**
     * Wenn {@code true}, wird das Sudoku-Grid in {@link #printGrid(String)} ausgegeben.
     */
    private static boolean doPrintGrid = false;

    /**
     * ANSI-Farbcode für helle blaue Hervorhebung in der Konsole.
     */
    private static final String LIGHT_BLUE = "\u001B[94m";

    /**
     * ANSI-Farbcode für orangefarbene Hervorhebung in der Konsole.
     */
    private static final String ORANGE = "\u001B[38;5;208m";

    /**
     * ANSI-Farbcode für weich-orange Hervorhebung in der Konsole.
     */
    private static final String SOFT_ORANGE = "\u001B[38;5;215m";

    /**
     * ANSI-Code zum Zurücksetzen der Farbe.
     */
    private static final String RESET = "\u001B[0m";

    /**
     * Allgemeines Log-Statement.
     *
     * @param message die auszugebende Nachricht
     */
    public static void log(String message) {
        System.out.println("[LOG] " + message);
    }

    /**
     * Fehlerausgabe. Fehler werden immer auf STDERR geschrieben.
     *
     * @param message die Fehlermeldung
     */
    public static void error(String message) {
        System.err.println("[ERROR] " + message);
    }

    /**
     * Informative Ausgabe.
     *
     * @param message die Informationsnachricht
     */
    public static void info(String message) {
        System.out.println("[INFO] " + message);
    }

    /**
     * Debug-Ausgabe. Wird nur ausgegeben, wenn {@link #debugMode} gesetzt ist.
     *
     * @param message die Debugnachricht
     */
    public static void debug(String message) {
        if (!debugMode) return;
        System.out.println("[DEBUG] " + message);
    }

    /**
     * Formatierte Ausgabe für Regelaufrufe.
     * Schreibt einen hervorgehobenen Block nur, wenn {@link #logRuleCalls} aktiv ist.
     *
     * @param message die Beschreibung des Regelaufrufs
     */
    public static void ruleCall(String message) {
        if (!logRuleCalls) return;
        System.out.println(LIGHT_BLUE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[RULE]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    /**
     * Formatierte Ausgabe für einzelne Methodenaufrufe.
     * Ausgabe erfolgt nur, wenn {@link #logMethodCalls} gesetzt ist.
     *
     * @param message die Beschreibung des Methodenaufrufs
     */
    public static void methodCall(String message) {
        if (!logMethodCalls) return;
        System.out.println(ORANGE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[METHOD]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    /**
     * Wie {@link #methodCall(String)}, aber für häufige Methodenaufrufe.
     * Ausgabe erfolgt nur, wenn {@link #logFrequentMethodCalls} gesetzt ist.
     *
     * @param message die Beschreibung des Methodenaufrufs
     */
    public static void frequentMethodCall(String message) {
        if (!logFrequentMethodCalls) return;
        System.out.println(SOFT_ORANGE + "- - - - - - - - - - - - - - - - - - - - - - - - -");
        System.out.println("[METHOD]" + " " + message);
        System.out.println("- - - - - - - - - - - - - - - - - - - - - - - - -" + RESET);
    }

    /**
     * Setzt den globalen Debug-Modus.
     *
     * <p>Wenn {@code true}, werden Debug/Info/Log-Ausgaben sowie {@link #printGrid(String)}
     * grundsätzlich erlaubt. Die spezialisierten Log-Flags können weiterhin einzeln
     * aktiviert oder deaktiviert werden; die Setter dafür haben jedoch nur dann Wirkung,
     * wenn {@link #debugMode} aktiviert ist.</p>
     *
     * @param debugMode true, um Debug/Info/Log-Ausgaben zu aktivieren
     */
    public static void setDebugMode(boolean debugMode) {
        Logger.debugMode = debugMode;
    }

    /**
     * Aktiviert oder deaktiviert das Logging von Regelaufrufen.
     * Dieser Setter wirkt nur, wenn {@link #debugMode} wahr ist.
     *
     * @param logRuleCalls true, um {@link #ruleCall(String)} Ausgaben zu erlauben
     */
    public static void setLogRuleCalls(boolean logRuleCalls) {if (debugMode) Logger.logRuleCalls = logRuleCalls;}

    /**
     * Aktiviert oder deaktiviert das Logging von Methodenaufrufen.
     * Dieser Setter wirkt nur, wenn {@link #debugMode} wahr ist.
     *
     * @param logMethodCalls true, um {@link #methodCall(String)} Ausgaben zu erlauben
     */
    public static void setLogMethodCalls(boolean logMethodCalls) {if (debugMode) Logger.logMethodCalls = logMethodCalls;}

    /**
     * Aktiviert oder deaktiviert das Logging häufiger Methodenaufrufe.
     * Dieser Setter wirkt nur, wenn {@link #debugMode} wahr ist.
     *
     * @param logFrequentMethodCalls true, um {@link #frequentMethodCall(String)} Ausgaben zu erlauben
     */
    public static void setLogFrequentMethodCalls(boolean logFrequentMethodCalls) {if (debugMode) Logger.logFrequentMethodCalls = logFrequentMethodCalls;}

    /**
     * Aktiviert oder deaktiviert die Ausgabe des Sudoku-Boards.
     * Dieser Setter wirkt nur, wenn {@link #debugMode} wahr ist.
     *
     * @param doPrintGrid true, um {@link #printGrid(String)} Ausgaben zu erlauben
     */
    public static void setDoPrintGrid(boolean doPrintGrid) {if (debugMode) Logger.doPrintGrid = doPrintGrid;}

    /**
     * Hilfsmethode zum Ausgabe eines 9x9 Sudoku-Boards aus einem 81-stelligen String.
     *
     * <p>Validierungen:
     * <ul>
     *   <li>Null-Eingabe wird mit {@link #error(String)} gemeldet.</li>
     *   <li>Whitespace wird entfernt; danach muss die Länge genau 81 betragen.</li>
     *   <li>Nur Ziffern 0-9 sind erlaubt.</li>
     * </ul>
     * Bei Validierungsfehlern wird kein Grid ausgegeben und stattdessen {@link #error(String)} aufgerufen.</p>
     *
     * @param raw ein String mit 81 Ziffern (Whitespace wird entfernt)
     */
    public static void printGrid(String raw) {
        if (!doPrintGrid) return;
        PrintStream out = System.out;
        if (raw == null) {
            Logger.error("Input is null");
            return;
        }
        String s = raw.replaceAll("\\s+", "");
        if (s.length() != 81) {
            Logger.error("Expected length 81, got " + s.length());
            return;
        }
        if (!s.matches("[0-9]{81}")) {
            Logger.error("Only digits 0-9 are allowed");
            return;
        }
        for (int r = 0; r < 9; r++) {
            if (r > 0 && r % 3 == 0) {
                out.println("------+-------+------");
            }
            StringBuilder line = new StringBuilder(20);
            for (int c = 0; c < 9; c++) {
                if (c > 0 && c % 3 == 0) line.append(" | ");
                char ch = s.charAt(r * 9 + c);
                line.append(ch);
                if (c % 3 != 2) line.append(' ');
            }
            out.println(line);
        }
    }
}
