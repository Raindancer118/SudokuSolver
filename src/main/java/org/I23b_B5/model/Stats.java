package org.I23b_B5.model;

public class Stats {
        private int rulesCount = 0;
        private int solvedPuzzles = 0;
        private int notSolvedPuzzles = 0;
        private int failedPuzzles = 0;

    public Stats() {
    }
        public int getRulesCount() {
        return rulesCount;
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

    public String formatSummary() {
        return "";
    }
}
