package org.I23b_B5.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt Statistiken während des Lösungsdurchlaufs.
 * Diese Klasse speichert Regelanwendungen, Lösungsstatus und
 * die finalen Ergebnis-Strings für die Ausgabe.
 */
public class Stats {

    // --- Felder aus dem UML ---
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


    /**
     * Speichert die finale String-Repräsentation eines gelösten Rätsels
     * für die spätere Ausgabe durch den Formatter.
     * @param resultLine Der formatierte String (z.B. "0001...81... gelöst")
     */
    public void saveSudoku(String resultLine) {

        this.solvedPuzzleStrings.add(resultLine);
    }
    public void addSudoku(String sudoku){
        this.solvedPuzzleStrings.add(sudoku);
    }


    /**
     * Gibt die Liste aller gespeicherten Rätsel-Strings zurück,
     * damit der Formatter sie in die Datei schreiben kann.
     * @return Eine Liste von Rätsel-Strings.
     */
    public List<String> getSolvedPuzzleStrings() {
        return this.solvedPuzzleStrings;
    }


    public void addRuleCount(int count) {
        this.rulesCount += count;
    }

    public void recordSolvedPuzzle() {
        this.solvedPuzzles++;
    }


    public void recordNotSolvedPuzzle() {
        this.notSolvedPuzzles++;
    }


    public void recordFailedPuzzle() {
        this.failedPuzzles++;
    }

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

    public List<String> getSudokus() {
        return this.solvedPuzzleStrings;
    }

    public int getRulesCount() {
        return this.rulesCount;
    }

    /**
     * Gibt die Anzahl der gelösten Rätsel zurück.
     */
    public int getSolvedPuzzles() {
        return this.solvedPuzzles;
    }

    /**
     * Gibt die Anzahl der nicht gelösten Rätsel zurück.
     */
    public int getNotSolvedPuzzles() {
        return this.notSolvedPuzzles;
    }

    /**
     * Gibt die Anzahl der fehlerhaften Rätsel zurück.
     */
    public int getFailedPuzzles() {
        return this.failedPuzzles;
    }

    /**
     * Gibt die Gesamtanzahl der verarbeiteten Rätsel zurück.
     */
    public int getTotalPuzzles() {
        return this.solvedPuzzleStrings.size();
    }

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
