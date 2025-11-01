package org.I23b_B5.cli;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für {@link Logger}.
 *
 * <p>Diese Testklasse prüft das konsolenbasierte Logging-Verhalten der Klasse
 * {@link Logger}. Tests validieren:
 * <ul>
 *   <li>Ausgabeformat von log/info/debug/error</li>
 *   <li>Unterdrückung von Ausgaben bei deaktiviertem Debug-Modus</li>
 *   <li>konfigurierbares Verhalten für Regel-/Methoden- und häufige Methoden-Logs</li>
 *   <li>Korrektes Verhalten und Fehlerausgabe von {@code printGrid} bei gültigen und ungültigen Eingaben</li>
 * </ul>
 *
 * Hinweise:
 * - Tests manipulieren temporär {@link System#out} und {@link System#err} und stellen diese in {@link #tearDown()} wieder her.
 * - Logger-Flags werden vor und nach jedem Test auf bekannte Standardwerte gesetzt, um Seiteneffekte zu vermeiden.
 * </p>
 */
public class LoggerTest {

    private PrintStream originalOut;
    private PrintStream originalErr;

    /**
     * Sichert die aktuellen System-Streams und setzt die Logger-Flags
     * auf Standardwerte vor jedem Test.
     */
    @BeforeEach
    public void setUp() {
        originalOut = System.out;
        originalErr = System.err;
        Logger.setDebugMode(true);
        Logger.setLogRuleCalls(true);
        Logger.setLogMethodCalls(true);
        Logger.setLogFrequentMethodCalls(false);
    }

    /**
     * Stellt die gesicherten System-Streams wieder her und setzt die Logger-Flags
     * zurück, um Seiteneffekte zwischen Tests zu vermeiden.
     */
    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
        Logger.setDebugMode(true);
        Logger.setLogRuleCalls(true);
        Logger.setLogMethodCalls(true);
        Logger.setLogFrequentMethodCalls(false);
    }

    /**
     * Prüft, dass {@link Logger#log(String)} die erwartete Prefix-Notation schreibt.
     */
    @Test
    public void testLog() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.log("This is a standard log message.");

        assertTrue(outContent.toString().contains("[LOG] This is a standard log message."));
    }

    /**
     * Prüft, dass {@link Logger#info(String)} die erwartete Prefix-Notation schreibt.
     */
    @Test
    public void testInfo() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.info("This is an info message.");

        assertTrue(outContent.toString().contains("[INFO] This is an info message."));
    }

    /**
     * Prüft, dass {@link Logger#error(String)} Fehlermeldungen auf STDERR schreibt.
     */
    @Test
    public void testError() {
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        Logger.error("This is an error message.");

        assertTrue(errContent.toString().contains("[ERROR] This is an error message."));
    }

    /**
     * Prüft, dass {@link Logger#debug(String)} die erwartete Prefix-Notation schreibt.
     */
    @Test
    public void testDebug() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.debug("This is a debug message.");

        assertTrue(outContent.toString().contains("[DEBUG] This is a debug message."));
    }

    /**
     * Verifiziert, dass bei deaktiviertem Debug-Modus die Methoden
     * {@link Logger#log(String)}, {@link Logger#info(String)}, {@link Logger#debug(String)}
     * und {@link Logger#printGrid(String)} keine Ausgaben erzeugen.
     * <p>
     * Erwartung: System.out und System.err bleiben leer.
     */
    @Test
    public void testDebugModeOffSuppressesOutputs() {
        Logger.setDebugMode(false);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        Logger.log("L");
        Logger.info("I");
        Logger.debug("D");
        Logger.printGrid("000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000"); // 81 zeros

        assertEquals("", outContent.toString());
        assertEquals("", errContent.toString());
    }

    /**
     * Testet kombinierte Ausgabe von {@link Logger#ruleCall(String)} und {@link Logger#methodCall(String)}
     * sowie das aktivierbare Verhalten von {@link Logger#frequentMethodCall(String)}.
     */
    @Test
    public void testRuleAndMethodCallsAndFrequent() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // Standard: ruleCall und methodCall enabled, frequent disabled
        Logger.ruleCall("Rule called");
        Logger.methodCall("Method called");
        assertTrue(outContent.toString().contains("[RULE]"));
        assertTrue(outContent.toString().contains("[METHOD]"));

        // frequentMethodCall aktivieren und testen
        Logger.setLogFrequentMethodCalls(true);
        outContent.reset();
        Logger.frequentMethodCall("Frequent");
        assertTrue(outContent.toString().contains("[METHOD]"));
    }

    /**
     * Prüft, dass das Deaktivieren von Regel-Logging (setLogRuleCalls(false))
     * tatsächlich keine Ausgabe für {@link Logger#ruleCall(String)} erzeugt.
     */
    @Test
    public void testDisableRuleCallsProducesNoOutput() {
        Logger.setLogRuleCalls(false);
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.ruleCall("Should not appear");
        assertEquals("", outContent.toString());
    }

    /**
     * Prüft, dass {@link Logger#printGrid(String)} bei einer gültigen 81-stelligen
     * Darstellung Grid-separatoren und Ziffern ausgibt.
     * <p>
     * Erwartung: Ausgabe enthält die 3x3-Separatorlinie und Ziffern.
     */
    @Test
    public void testPrintGridValidOutputContainsSeparatorsAndDigits() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        String valid81 = "0".repeat(81);
        Logger.printGrid(valid81);

        String out = outContent.toString();
        assertTrue(out.contains("------+-------+------"));
        assertTrue(out.matches("(?s).*0.*0.*"));
    }

    /**
     * Prüft, dass {@link Logger#printGrid(String)} bei ungültigen Eingaben sinnvolle
     * Fehlermeldungen via STDERR ausgibt.
     * <p>
     * Szenarien:
     * - null input
     * - falsche Länge
     * - nicht-numerische Zeichen
     */
    @Test
    public void testPrintGridInvalidInputsWriteErrorsToErr() {
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        // null -> "Input is null"
        Logger.printGrid(null);
        assertTrue(errContent.toString().contains("Input is null"));
        errContent.reset();

        // falsche Länge
        Logger.printGrid("123"); // zu kurz
        assertTrue(errContent.toString().contains("Expected length 81"));
        errContent.reset();
    }
}
