package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implements the X-Wing rule for solving Sudoku puzzles.
 * The X-Wing rule identifies patterns in rows or columns where a candidate
 * appears exactly twice, forming a rectangle, and eliminates the candidate
 * from other cells in the intersecting rows or columns.
 */
public class XWingRule implements IRule {

    /**
     * Constructor for the XWingRule class.
     * Logs an easter egg message upon initialization.
     */
    public XWingRule() {
        // easterEgg();
    }

    /**
     * Applies the X-Wing rule to the given Sudoku grid.
     *
     * @param grid The Sudoku grid to which the rule is applied.
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return The total number of changes made to the grid.
     */
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.methodCall("------ XWingRule: apply() ------");
        Logger.ruleCall("------ XWingRule: apply() ------");
        int totalChanges = 0;
        for (int candidate = 1; candidate <= 9; candidate++) {
            totalChanges += findXWingInRows(grid, candidate, counter);
            if(totalChanges > 0){
                return totalChanges;
            }

            totalChanges += findXWingInColumns(grid, candidate, counter);
            if(totalChanges > 0){
                return totalChanges;
            }
        }
        return totalChanges;
    }

    /**
     * Finds patterns of candidates in rows or columns that match the X-Wing rule.
     *
     * @param grid The Sudoku grid to search for patterns.
     * @param candidate The candidate number to search for.
     * @param searchRows If true, searches rows; otherwise, searches columns.
     * @return A map where the keys are pairs of indices (columns or rows) and
     *         the values are lists of rows or columns where the pattern occurs.
     */
    private Map<List<Integer>, List<Integer>> findPatterns(Grid grid, int candidate, boolean searchRows) {
        Logger.methodCall("------ XWingRule: findPatterns() ------");
        Map<List<Integer>, List<Integer>> patterns = new HashMap<>();

        for (int outer = 0; outer < 9; outer++) {
            List<Integer> candidateIndices = new ArrayList<>();
            for (int inner = 0; inner < 9; inner++) {
                int r = searchRows ? outer : inner;
                int c = searchRows ? inner : outer;

                Field field = grid.getField(r, c);
                if (field.getValue() == 0 && field.showCandidates().contains(candidate)) {
                    candidateIndices.add(inner);
                }
            }

            if (candidateIndices.size() == 2) {
                patterns.computeIfAbsent(candidateIndices, k -> new ArrayList<>()).add(outer);
            }
        }
        return patterns;
    }

    /**
     * Searches for X-Wing patterns in rows and eliminates candidates in the intersecting columns.
     *
     * @param grid The Sudoku grid to search for X-Wing patterns.
     * @param candidate The candidate number to search for.
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return The number of changes made to the grid.
     */
    private int findXWingInRows(Grid grid, int candidate, Stats counter) {
        Logger.methodCall("------ XWingRule: findXWingInRows() ------");
        Map<List<Integer>, List<Integer>> rowPatterns = findPatterns(grid, candidate, true);
        int changes = 0;
        int applied = 0;

        for (Map.Entry<List<Integer>, List<Integer>> entry : rowPatterns.entrySet()) {
            List<Integer> cols = entry.getKey();
            List<Integer> rows = entry.getValue();
            if (rows.size() >= 2) {
                for (int i = 0; i < rows.size(); i++) {
                    for (int j = i + 1; j < rows.size(); j++) {
                        applied++;
                        int r1 = rows.get(i);
                        int r2 = rows.get(j);
                        int c1 = cols.get(0);
                        int c2 = cols.get(1);
                        Logger.debug("XWingRule: Found ROW X-Wing for candidate " + candidate + " in rows " + r1 + ", " + r2 + " and columns " + c1 + ", " + c2);
                        changes += eliminateInColumns(grid, candidate, r1, r2, c1, c2);
                        if(changes > 0){
                            counter.addRuleCount(applied);
                            return changes;
                        }
                    }
                }
            }
        }
        counter.addRuleCount(applied);
        return changes;
    }

    /**
     * Searches for X-Wing patterns in columns and eliminates candidates in the intersecting rows.
     *
     * @param grid The Sudoku grid to search for X-Wing patterns.
     * @param candidate The candidate number to search for.
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return The number of changes made to the grid.
     */
    private int findXWingInColumns(Grid grid, int candidate, Stats counter) {
        Logger.methodCall("------ XWingRule: findXWingInColumns() ------");
        Map<List<Integer>, List<Integer>> colPatterns = findPatterns(grid, candidate, false);
        int changes = 0;
        int applied = 0;

        for (Map.Entry<List<Integer>, List<Integer>> entry : colPatterns.entrySet()) {
            List<Integer> rows = entry.getKey();
            List<Integer> cols = entry.getValue();
            if (cols.size() >= 2) {
                for (int i = 0; i < cols.size(); i++) {
                    for (int j = i + 1; j < cols.size(); j++) {
                        applied++;
                        int c1 = cols.get(i);
                        int c2 = cols.get(j);
                        int r1 = rows.get(0);
                        int r2 = rows.get(1);
                        Logger.debug("XWingRule: Found COLUMN X-Wing for candidate " + candidate + " in columns " + c1 + ", " + c2 + " and rows " + r1 + ", " + r2);
                        changes += eliminateInRows(grid, candidate, r1, r2, c1, c2);
                        if(changes > 0){
                            counter.addRuleCount(applied);
                            return changes;
                        }
                    }
                }
            }
        }
        counter.addRuleCount(applied);
        return changes;
    }

    /**
     * Eliminates a candidate from a specific row or column, skipping specified indices.
     *
     * @param grid The Sudoku grid to modify.
     * @param candidate The candidate number to eliminate.
     * @param inRow If true, eliminates candidates in a row; otherwise, in a column.
     * @param fixedIndex The fixed row or column index.
     * @param skip1 The first index to skip.
     * @param skip2 The second index to skip.
     * @return The number of changes made to the grid.
     */
    private int eliminateCandidateInLine(Grid grid, int candidate, boolean inRow, int fixedIndex, int skip1, int skip2) {
        Logger.methodCall("------ XWingRule: eliminateCandidateInLine() ------");
        int changesMade = 0;
        String logPrefix = inRow ? "(Col-based)" : "(Row-based)";

        for (int i = 0; i < 9; i++) {
            if (i != skip1 && i != skip2) {
                int r = inRow ? fixedIndex : i;
                int c = inRow ? i : fixedIndex;

                Field field = grid.getField(r, c);
                if (field.getValue() == 0 && field.showCandidates().contains(candidate)) {
                    if (field.removeCandidate(candidate)) {
                        Logger.debug("XWingRule: " + logPrefix + " Removed candidate " + candidate + " from field (" + r + "," + c + ")");
                        changesMade++;
                    }
                }
            }
        }
        return changesMade;
    }

    /**
     * Eliminates a candidate from intersecting columns based on the X-Wing pattern.
     *
     * @param grid The Sudoku grid to modify.
     * @param candidate The candidate number to eliminate.
     * @param r1 The first row index of the X-Wing pattern.
     * @param r2 The second row index of the X-Wing pattern.
     * @param c1 The first column index of the X-Wing pattern.
     * @param c2 The second column index of the X-Wing pattern.
     * @return The number of changes made to the grid.
     */
    private int eliminateInColumns(Grid grid, int candidate, int r1, int r2, int c1, int c2) {
        Logger.methodCall("------ XWingRule: eliminateInColumns() ------");
        int changesMade = eliminateCandidateInLine(grid, candidate, false, c1, r1, r2);
        changesMade += eliminateCandidateInLine(grid, candidate, false, c2, r1, r2);
        return changesMade;
    }

    /**
     * Eliminates a candidate from intersecting rows based on the X-Wing pattern.
     *
     * @param grid The Sudoku grid to modify.
     * @param candidate The candidate number to eliminate.
     * @param r1 The first row index of the X-Wing pattern.
     * @param r2 The second row index of the X-Wing pattern.
     * @param c1 The first column index of the X-Wing pattern.
     * @param c2 The second column index of the X-Wing pattern.
     * @return The number of changes made to the grid.
     */
    private int eliminateInRows(Grid grid, int candidate, int r1, int r2, int c1, int c2) {
        Logger.methodCall("------ XWingRule: eliminateInRows() ------");
        int changesMade = eliminateCandidateInLine(grid, candidate, true, r1, c1, c2);
        changesMade += eliminateCandidateInLine(grid, candidate, true, r2, c1, c2);
        return changesMade;
    }

    /**
     * Logs an easter egg message to the console.
     */
    private void easterEgg() {
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣠⣤⣀⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣀⢿⡤⠤⠬⣉⣉⣿⣿⣆⣀⣠⣤⡀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣴⣶⣦⡄⢠⡄⠀⠀⠀⠀⠀⣤⢶⡿⣾⣿⣿⡿⡷⢦⣾⠿⠿⠛⠻⣿⡿⠆⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣎⡒⠁⢠⢊⠕⠛⠭⣑⠶⠶⣭⣠⠍⣓⠉⠀⠀⣩⣴⠟⠁⠀⠀⠀⠀⠈⠃⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢀⣤⢲⣒⣄⡀⠀⠀⠀⠀⠀⠀⠀⢇⣇⣀⡏⠜⠂⠤⡰⠁⣰⡿⣿⣿⣽⡔⠁⣠⡾⠋⠁⣀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⡞⡰⠁⡠⢒⡭⢕⡢⢄⣠⣤⠒⣭⣵⣞⢶⣯⣝⣒⣤⡥⢤⣿⣿⣿⣿⡿⣿⣿⢿⡻⣽⢿⣿⣽⢲⡦⣤⣀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢯⣇⢰⢡⠧⡀⣠⠞⣩⣭⣶⣭⡒⢭⡿⣿⣞⠛⣯⣷⣾⣿⣿⣿⣟⣿⣿⣽⡞⣿⡱⣏⣻⣭⣷⡻⠾⣿⣿⣷⣄⣴⣤⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢉⠟⢼⡀⠃⣼⣿⣿⣿⣿⣷⠀⠳⡻⡟⣾⣮⡻⢿⣯⣿⣿⣿⠳⣿⣿⣿⣯⠟⠛⠉⠉⠀⠀⠀⠈⠉⠁⠉⢿⡿⠂");
        Logger.info("⠀⠀⡀⠀⠀⠀⠀⢀⣀⠤⡔⡲⠽⢦⣀⠏⠺⣄⣿⣷⣾⣷⣷⣿⣧⣀⠙⠤⣟⣛⣛⣶⣙⣛⡭⠕⠊⠋⢻⣿⣿⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⢰⣽⠿⣷⡴⣶⣭⣷⣾⣭⡿⠈⢦⣀⣷⣄⢠⣾⣿⣿⣿⣿⣿⣿⣷⣽⣯⣶⣦⣄⡀⠀⠉⠹⢦⣴⣠⡀⡀⡅⠹⣦⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠘⠷⡀⢈⣣⡻⣜⣫⡁⠀⠀⢀⣀⣩⣭⣼⣾⡿⣟⢿⡯⢿⣳⣟⣾⡽⣏⢿⡼⣝⣳⢖⡤⣀⠀⠈⠑⠧⣁⢀⠂⠙⠱⣤⣀⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠹⣳⣿⣿⣮⣽⠶⠾⠛⠛⣩⣟⣟⡳⣭⢛⡿⢾⣹⢟⣽⣯⣿⣽⢾⠧⢟⣭⢯⢟⡾⣽⣫⢶⢤⣄⡀⠙⢣⡦⠖⢋⡥⢭⡓⢄⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠉⠉⣮⣒⡶⡄⢀⣴⡺⣭⠷⣎⢷⣱⠯⠚⣁⣼⡾⣿⣿⣷⣿⣿⠀⠀⠀⠉⠙⠚⠵⢏⣯⡷⡾⣽⠛⠉⠑⠢⣌⠛⢏⠈⠳⠙⢆⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⢿⠟⢯⣵⣿⣳⣽⢲⡏⠟⠚⣁⣴⠾⠛⠛⠿⣿⣷⣿⣿⠟⠀⠀⠀⠀⠀⠀⠀⠀⠀⠉⠉⠛⢿⣶⣤⣀⠀⠑⢄⠃⠀⠀⡠⠃⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⢠⡞⠉⢷⣯⠞⡺⠕⣀⣴⠾⠋⠁⠀⠀⠀⠀⠈⠉⠉⁁⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠉⠛⠛⠷⠦⠵⠖⠋⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠈⠳⡀⠈⢯⣩⣴⠟⠋⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠙⣖⣭⣿⡆⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠻⢿⡿⡇⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣜⣽⣾⡇⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠘⠋⠙⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
    }
}
