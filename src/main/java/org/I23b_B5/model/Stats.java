package org.I23b_B5.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt Statistiken während des Lösungsdurchlaufs.
 * Diese Klasse speichert Regelanwendungen, Lösungsstatus und
 * die finalen Ergebnis-Strings für die Ausgabe.
 */
public class Stats {
    private int rulesCount;
    private int solvedPuzzles;
    private int notSolvedPuzzles;
    private int failedPuzzles;
    private List<String> solvedPuzzleStrings;

    public Stats() {
        this.rulesCount = 0;
        this.solvedPuzzles = 0;
        this.notSolvedPuzzles = 0;
        this.failedPuzzles = 0;

        // Initialisierung der neuen Liste
        this.solvedPuzzleStrings = new ArrayList<>();
    }


    // Speichert die String-Ausgabe eines verarbeiteten Sudokus in der internen Liste
    public void saveSudoku(String resultLine) {

        this.solvedPuzzleStrings.add(resultLine);
    }

    // Addiert die Anzahl der Regelanwendungen, die bei der Bearbeitung eines Sudokus vorgenommen wurden
    public void addRuleCount(int count) {
        this.rulesCount += count;
    }

    // Erhöht den Zähler für erfolgreich gelöste Rätsel um eins
    public void recordSolvedPuzzle() {
        this.solvedPuzzles++;
    }

    // Erhöht den Zähler für Rätsel, die der Solver nicht lösen konnte
    public void recordNotSolvedPuzzle() {
        this.notSolvedPuzzles++;
    }

    // Erhöht den Zähler für Rätsel, die zu einem Fehler oder einem ungültigen Zustand geführt haben
    public void recordFailedPuzzle() {
        this.failedPuzzles++;
    }

    // Hilfsmethode. Sie nimmt einen Status-String entgegen und ruft basierend darauf die korrekte record-Methode auf.
    public void recordStatus(String statusString) {
        // Stellt sicher, dass der String nicht null ist, um Fehler zu vermeiden
        if (statusString == null) {
            return;
        }
        // Verwendet String-Vergleich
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

    // Gibt die Liste der gespeicherten Sudoku-Ausgabe-Strings zurück
    public List<String> getSudokus() {
        return this.solvedPuzzleStrings;
    }

    // Gibt die Werte von rulesCount wieder
    public int getRulesCount() {
        return this.rulesCount;
    }

    // Gibt die Werte von solvedPuzzles wieder
    public int getSolvedPuzzles() {
        return this.solvedPuzzles;
    }


    //Gibt die Anzahl der nicht gelösten Rätsel zurück.
    public int getNotSolvedPuzzles() {
        return this.notSolvedPuzzles;
    }


    // Gibt die Anzahl der fehlerhaften Rätsel zurück.
    public int getFailedPuzzles() {
        return this.failedPuzzles;
    }


    // Gibt die Gesamtanzahl der verarbeiteten Rätsel zurück.
    public int getTotalPuzzles() {
        return this.solvedPuzzleStrings.size();
    }

    // Aufbereitung der Statistiken
    public String formatSummary() {
        // Die Gesamtzahl der Rätsel basiert auf der Anzahl der gespeicherten Strings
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
