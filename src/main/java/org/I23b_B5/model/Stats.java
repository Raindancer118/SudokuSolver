package org.I23b_B5.model;

import org.I23b_B5.cli.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Verwaltet und sammelt Laufzeit-Statistiken über den gesamten Sudoku-Lösungsprozess.
 *
 * <p>Diese Klasse dient als zentraler Datenspeicher für alle Metriken, einschließlich der Gesamtzahl
 * der angewandten Regeln, des Status jedes verarbeiteten Rätsels (gelöst, nicht gelöst, fehlerhaft)
 * und der finalen Ergebnis-Strings der gelösten Gitter.
 *
 * <p>Sie wird einmal instanziiert und zwischen der Kommandozeilen-Schnittstelle ({@code Interacter})
 * und dem Lösungsmechanismus ({@code RulesLawyer}) übergeben. Sie stellt Methoden wie {@code addRuleCount}
 * und {@code recordStatus} bereit, um den Fortschritt zu verfolgen. Dies gewährleistet, dass die
 * Erfassung der Lösungsmetriken von der eigentlichen Lösungslogik entkoppelt ist.
 *
 * <p>Die abschließende Methode {@code formatSummary()} aggregiert alle gesammelten Daten zu einem
 * Bericht für die Konsolen- oder Dateiausgabe.
 */
public class Stats {
    /** Die Gesamtzahl der Regelanwendungen für alle gelösten Rätsel. */
    private int rulesCount;
    /** Die Anzahl der erfolgreich gelösten Rätsel. */
    private int solvedPuzzles;
    /** Die Anzahl der Rätsel, die der Löser nicht lösen konnte. */
    private int notSolvedPuzzles;
    /** Die Anzahl der Rätsel, die zu einem Fehler oder einem ungültigen Zustand geführt haben. */
    private int failedPuzzles;
    /** Eine Liste zum Speichern der endgültigen Ausgabestrings für jedes verarbeitete Rätsel. */
    private List<String> solvedPuzzleStrings;

    /**
     * Konstruktor für die Klasse „Stats“.
     * Initialisiert alle Zähler auf Null und bereitet die Liste für die Speicherung der Ergebnisse vor.
     */
    public Stats() {
        Logger.methodCall("------ Stats-Constructor () ------");
        this.rulesCount = 0;
        this.solvedPuzzles = 0;
        this.notSolvedPuzzles = 0;
        this.failedPuzzles = 0;

        // Initialisiert die Liste zum Speichern der Puzzle-Ergebniszeichenfolgen.
        this.solvedPuzzleStrings = new ArrayList<>();
    }


    /**
     * Speichert die Zeichenfolgenausgabe eines verarbeiteten Sudoku-Rätsels in der internen Liste.
     *
     * @param resultLine Die zu speichernde Ergebniszeile (einschließlich Status und Lösung/Eingabe).
     */
    public void saveSudoku(String resultLine) {
        Logger.methodCall("------ Stats: saveSudoku() ------");
        this.solvedPuzzleStrings.add(resultLine);
    }

    /**
     * Fügt die Anzahl der Regelanwendungen hinzu, die während der Bearbeitung eines Sudoku-Rätsels durchgeführt wurden.
     *
     * @param count Die Anzahl der Regelanwendungen, die zur Gesamtzahl hinzugefügt werden sollen.
     */
    public void addRuleCount(int count) {
        Logger.frequentMethodCall("------ Stats: addRuleCount() ------");
        this.rulesCount += count;
    }

    /**
     * Erhöht den Zähler für erfolgreich gelöste Rätsel um eins.
     */
    public void recordSolvedPuzzle() {
        Logger.methodCall("------ Stats: recordSolvedPuzzle() ------");
        this.solvedPuzzles++;
    }

    /**
     * Erhöht den Zähler für Rätsel, die der Löser nicht lösen konnte.
     */
    public void recordNotSolvedPuzzle() {
        Logger.methodCall("------ Stats: recordNotSolvedPuzzle() ------");
        this.notSolvedPuzzles++;
    }

    /**
     * Erhöht den Zähler für Rätsel, die zu einem Fehler oder einem ungültigen Zustand geführt haben.
     */
    public void recordFailedPuzzle() {
        Logger.methodCall("------ Stats: recordFailedPuzzle() ------");
        this.failedPuzzles++;
    }

    /**
     * Hilfsmethode.
     * Nimmt eine Statuszeichenfolge entgegen und ruft basierend darauf die richtige Aufzeichnungsmethode auf.
     *
     * @param statusString Der Statusstring (z. B. „gelöst“, „ungelöst“, „fehlerhaft“), der aufgezeichnet werden soll.
     */
    public void recordStatus(String statusString) {
        Logger.methodCall("------ Stats: recordStatus() ------");
        // Stellt sicher, dass die Zeichenfolge nicht null ist, um Fehler zu vermeiden.
        if (statusString == null) {
            return;
        }
        // Verwendet string comparison
        switch (statusString) {
            case "gelöst":
                recordSolvedPuzzle();
                break;
            case "nicht gelöst":
                recordNotSolvedPuzzle();
                break;
            case "fehlerhaft":
                recordFailedPuzzle();
                break;
        }
    }

    /**
     * Gibt die Liste der gespeicherten Sudoku-Ausgabestrings zurück.
     * @return Ein {@code List<String>} der die Ergebniszeilen aller bearbeiteten Sudokus enthält.
     */
    public List<String> getSudokus() {
        Logger.methodCall("------ Stats: getSudokus() ------");
        return this.solvedPuzzleStrings;
    }

    /**
     * Gibt die Gesamtzahl der Regelanwendungen zurück.
     *
     * @return Den Wert von {@code rulesCount}.
     */
    public int getRulesCount() {
        Logger.methodCall("------ Stats: getRulesCount() ------");
        return this.rulesCount;
    }

    /**
     * Gibt die Anzahl der erfolgreich gelösten Rätsel zurück.
     *
     * @return Den Wert von {@code solvedPuzzles}.
     */
    public int getSolvedPuzzles() {
        Logger.methodCall("------ Stats: getSolvedPuzzles() ------");
        return this.solvedPuzzles;
    }


    /**
     * Gibt die Anzahl der ungelösten Rätsel zurück.
     *
     * @return Die Anzahl der Rätsel, die der Löser nicht lösen konnte.
     */
    public int getNotSolvedPuzzles() {
        Logger.methodCall("------ Stats: getNotSolvedPuzzles() ------");
        return this.notSolvedPuzzles;
    }


    /**
     * Gibt die Anzahl der fehlgeschlagenen Rätsel zurück.
     *
     * @return Die Anzahl der Puzzles, die fehlgeschlagen sind oder in einen ungültigen Zustand geraten sind.
     */
    public int getFailedPuzzles() {
        Logger.methodCall("------ Stats: getFailedPuzzles() ------");
        return this.failedPuzzles;
    }


    /**
     * Gibt die Gesamtzahl der bearbeiteten Rätsel zurück.
     *
     * @return Die Gesamtzahl der Rätsel, basierend auf der Größe der Ergebnis Liste.
     */
    public int getTotalPuzzles() {
        Logger.methodCall("------ Stats: getTotalPuzzles() ------");
        return this.solvedPuzzleStrings.size();
    }

    /**
     * Formatiert die gesammelten Statistiken zu einer für die Konsolenausgabe geeigneten Zusammenfassungszeichenfolge.
     *
     * @return Eine mehrzeilige Zeichenfolge, die die Lösungsergebnisse zusammenfasst.
     */
    public String formatSummary() {
        Logger.methodCall("------ Stats: formatSummary() ------");
        // Die Gesamtzahl der Rätsel basiert auf der Anzahl der gespeicherten Zeichenfolgen.
        int totalPuzzles = this.solvedPuzzleStrings.size();
        return String.join("\n",
                String.format("%d Sudokus", totalPuzzles),
                String.format("%d gelöst", this.solvedPuzzles),
                String.format("%d nicht gelöst", this.notSolvedPuzzles),
                String.format("%d fehlerhaft", this.failedPuzzles),
                String.format("%d Regelanwendungen", this.rulesCount)
        );
    }
}
