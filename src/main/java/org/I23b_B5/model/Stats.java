package org.I23b_B5.model;
import java.util.ArrayList;
import java.util.List;

public class Stats {
        private int rulesCount = 0;
        private int solvedPuzzles = 0;
        private int notSolvedPuzzles = 0;
        private int failedPuzzles = 0;
        private List<String> solvedPuzzleStrings;

    public Stats() {
        this.rulesCount = 0;
        this.solvedPuzzles = 0;
        this.notSolvedPuzzles = 0;
        this.failedPuzzles = 0;
        this.solvedPuzzleStrings = new ArrayList<>();
    }
    public void addSudoku(String resultLine) {
        this.solvedPuzzleStrings.add(resultLine);
    }

    public List<String> getSolvedPuzzleStrings() {
        return this.solvedPuzzleStrings;
    }

    public int getFailedPuzzles() {
        return failedPuzzles;
    }

    public int getNotSolvedPuzzles() {
        return notSolvedPuzzles;
    }

    public int getSolvedPuzzles() {
        return solvedPuzzles;
    }

    public void addRuleCount(int i) {
    }

    public void recordFailedPuzzle() {
    }

    public void recordNotSolvedPuzzle() {
    }

    public void recordSolvedPuzzle() {
    }

    public void recordStatus(String statusString) {

        switch (statusString) {
            [cite_start]case "gelöst":
                recordSolvedPuzzle();
                break;
            [cite_start]case "nicht gelöst": // [cite: 7, 9]
                recordNotSolvedPuzzle();
                break;
            [cite_start]case "fehlerhaft": // [cite: 7, 12]
                recordFailedPuzzle();
                break;
        }
    }

    public String formatSummary() { //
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
