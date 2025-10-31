package org.I23b_B5.model;

import org.I23b_B5.cli.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects statistics during the solving run.
 * This class stores rule applications, solving status, and
 * the final result strings for output.
 */
public class Stats {
    /** The total count of rule applications across all solved puzzles. */
    private int rulesCount;
    /** The number of puzzles that were successfully solved. */
    private int solvedPuzzles;
    /** The number of puzzles that the solver could not solve. */
    private int notSolvedPuzzles;
    /** The number of puzzles that led to an error or an invalid state. */
    private int failedPuzzles;
    /** A list to store the final output strings for each processed puzzle. */
    private List<String> solvedPuzzleStrings;

    /**
     * Constructor for the Stats class. Initializes all counters to zero
     * and prepares the list for storing results.
     */
    public Stats() {
        Logger.methodCall("------ Stats-Constructor () ------");
        this.rulesCount = 0;
        this.solvedPuzzles = 0;
        this.notSolvedPuzzles = 0;
        this.failedPuzzles = 0;

        // Initializes the list for storing puzzle result strings
        this.solvedPuzzleStrings = new ArrayList<>();
    }


    /**
     * Stores the string output of a processed Sudoku puzzle in the internal list.
     *
     * @param resultLine The result line (including status and solution/input) to be stored.
     */
    public void saveSudoku(String resultLine) {
        Logger.methodCall("------ Stats: saveSudoku() ------");
        this.solvedPuzzleStrings.add(resultLine);
    }

    /**
     * Adds the number of rule applications performed while processing a Sudoku puzzle.
     *
     * @param count The number of rule applications to add to the total count.
     */
    public void addRuleCount(int count) {
        Logger.frequentMethodCall("------ Stats: addRuleCount() ------");
        this.rulesCount += count;
    }

    /**
     * Increments the counter for successfully solved puzzles by one.
     */
    public void recordSolvedPuzzle() {
        Logger.methodCall("------ Stats: recordSolvedPuzzle() ------");
        this.solvedPuzzles++;
    }

    /**
     * Increments the counter for puzzles that the solver could not solve.
     */
    public void recordNotSolvedPuzzle() {
        Logger.methodCall("------ Stats: recordNotSolvedPuzzle() ------");
        this.notSolvedPuzzles++;
    }

    /**
     * Increments the counter for puzzles that led to an error or an invalid state.
     */
    public void recordFailedPuzzle() {
        Logger.methodCall("------ Stats: recordFailedPuzzle() ------");
        this.failedPuzzles++;
    }

    /**
     * Helper method. Takes a status string and calls the correct recording method based on it.
     *
     * @param statusString The status string (e.g., "gelöst", "nicht gelöst", "fehlerhaft") to record.
     */
    public void recordStatus(String statusString) {
        Logger.methodCall("------ Stats: recordStatus() ------");
        // Ensures that the string is not null to avoid errors
        if (statusString == null) {
            return;
        }
        // Uses string comparison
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
     * Returns the list of stored Sudoku output strings.
     * @return A {@code List<String>} containing the result lines of all processed Sudokus.
     */
    public List<String> getSudokus() {
        Logger.methodCall("------ Stats: getSudokus() ------");
        return this.solvedPuzzleStrings;
    }

    /**
     * Returns the total count of rule applications.
     *
     * @return The value of {@code rulesCount}.
     */
    public int getRulesCount() {
        Logger.methodCall("------ Stats: getRulesCount() ------");
        return this.rulesCount;
    }

    /**
     * Returns the count of successfully solved puzzles.
     *
     * @return The value of {@code solvedPuzzles}.
     */
    public int getSolvedPuzzles() {
        Logger.methodCall("------ Stats: getSolvedPuzzles() ------");
        return this.solvedPuzzles;
    }


    /**
     * Returns the count of not solved puzzles.
     *
     * @return The number of puzzles the solver could not complete.
     */
    public int getNotSolvedPuzzles() {
        Logger.methodCall("------ Stats: getNotSolvedPuzzles() ------");
        return this.notSolvedPuzzles;
    }


    /**
     * Returns the count of failed puzzles.
     *
     * @return The number of puzzles that failed or entered an invalid state.
     */
    public int getFailedPuzzles() {
        Logger.methodCall("------ Stats: getFailedPuzzles() ------");
        return this.failedPuzzles;
    }


    /**
     * Returns the total number of processed puzzles.
     *
     * @return The total count of puzzles, based on the size of the result string list.
     */
    public int getTotalPuzzles() {
        Logger.methodCall("------ Stats: getTotalPuzzles() ------");
        return this.solvedPuzzleStrings.size();
    }

    /**
     * Formats the collected statistics into a summary string suitable for console output.
     *
     * @return A multi-line string summarizing the solving results.
     */
    public String formatSummary() {
        Logger.methodCall("------ Stats: formatSummary() ------");
        // The total number of puzzles is based on the number of stored strings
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
