package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;

public class RulesLawyer {

    private final ArrayList<IRule> rules;
    private final Grid grid;
    private final Stats stats;
    private int runs;

    public RulesLawyer(ArrayList<IRule> rules, Grid grid, Stats stats) {
        this.rules = rules;
        this.grid = grid;
        this.stats = stats;
    }

    public void solve() {
        Logger.debug("------ RulesLawyer: solve() ------");
        final int MAX_RUNS = 100;

        if (rules == null || rules.isEmpty()) {
            Logger.debug("RulesLawyer: No rules configured.");
            grid.setStatus(2);
            stats.recordStatus("nicht gelöst");
            return;
        }

        int currentIndex = 0;

        while (runs < MAX_RUNS) {

            int initialState = checkSolved();
            if (initialState == 1) { // Gelöst
                Logger.debug("RulesLawyer: Sudoku is solved.");
                grid.setStatus(1);
                stats.recordStatus("gelöst");
                stats.saveSudoku(grid.toString());
                return;
            } else if (initialState == 2) { // Ungültig
                Logger.debug("RulesLawyer: Sudoku is invalid.");
                grid.setStatus(2);
                stats.recordStatus("fehlerhaft");
                stats.saveSudoku(grid.toString());
                return;
            }

            runs++;
            int changesInFullCycle = 0;

            for (int step = 0; step < rules.size(); step++) {
                IRule rule = rules.get(currentIndex);

                int totalChangesForRule = 0;
                int changes;
                do {
                    changes = rule.apply(grid);
                    if (changes > 0) {
                        totalChangesForRule += changes;
                        Logger.debug("RulesLawyer: Rule '" + rule.getClass().getSimpleName() + "' made " + changes + " changes.");
                        Logger.debug("Grid state after " + rule.getClass().getSimpleName() + ": " + grid.toString());
                        try {
                            stats.addRuleCount(changes);
                        } catch (Throwable ignored) {}

                        int stateAfter = checkSolved();
                        if (stateAfter == 2) {
                            Logger.error("RulesLawyer: Sudoku became invalid. Aborting.");
                            grid.setStatus(2);
                            stats.recordStatus("fehlerhaft");
                            stats.saveSudoku(grid.toString());
                            return;
                        } else if (stateAfter == 1) {
                            Logger.debug("RulesLawyer: Sudoku solved during round.");
                            grid.setStatus(1);
                            stats.recordStatus("gelöst");
                            stats.saveSudoku(grid.toString());
                            return;
                        }
                    }
                } while (changes > 0);

                if (totalChangesForRule > 0) {
                    changesInFullCycle += totalChangesForRule;
                }

                currentIndex = (currentIndex + 1) % rules.size();
            }

            if (changesInFullCycle == 0) {
                int state = checkSolved();
                if (state == 1) {
                    Logger.debug("RulesLawyer: Sudoku is solved.");
                    grid.setStatus(1);
                    stats.recordStatus("gelöst");
                    stats.saveSudoku(grid.toString());
                    return;
                } else if (state == 2) {
                    Logger.debug("RulesLawyer: Sudoku is invalid.");
                    grid.setStatus(2);
                    stats.recordStatus("fehlerhaft");
                    stats.saveSudoku(grid.toString());
                    return;
                } else {
                    Logger.debug("RulesLawyer: No further changes possible, puzzle unsolved.");
                    grid.setStatus(2);
                    stats.recordStatus("nicht gelöst");
                    return;
                }
            }
        }

        Logger.debug("RulesLawyer: Maximum runs reached, stopping.");
        int finalState = checkSolved();
        if (finalState == 1) {
            grid.setStatus(1);
            stats.recordStatus("gelöst");
            stats.saveSudoku(grid.toString());
        } else if (finalState == 2) {
            grid.setStatus(2);
            stats.recordStatus("fehlerhaft");
            stats.saveSudoku(grid.toString());
        } else {
            grid.setStatus(2);
            stats.recordStatus("nicht gelöst");
        }
    }

    public int checkSolved() {
        Logger.debug("------ RulesLawyer: checkSolved() ------");

        boolean hasEmpty = false;

        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];

            Field[] row = grid.getRow(i);
            if (row != null) {
                for (Field f : row) {
                    if (f == null) continue;
                    int v = f.getValue();
                    if (v == 0) { hasEmpty = true; continue; }
                    if (v < 0 || v > 9) {
                        Logger.debug("Invalid value detected in row " + i + ": " + v);
                        return 2;
                    }
                    if (rowSeen[v]) {
                        Logger.debug("Duplicate detected in row " + i + ": " + v);
                        return 2;
                    }
                    rowSeen[v] = true;
                }
            }

            Field[] col = grid.getColumn(i);
            if (col != null) {
                for (Field f : col) {
                    if (f == null) continue;
                    int v = f.getValue();
                    if (v == 0) { hasEmpty = true; continue; }
                    if (v < 0 || v > 9) {
                        Logger.debug("Invalid value detected in column " + i + ": " + v);
                        return 2;
                    }
                    if (colSeen[v]) {
                        Logger.debug("Duplicate detected in column " + i + ": " + v);
                        return 2;
                    }
                    colSeen[v] = true;
                }
            }
        }

        for (int box = 0; box < 9; box++) {
            boolean[] seen = new boolean[10];
            Field[] nine = grid.getNineBox(box);
            if (nine == null) continue;

            for (Field f : nine) {
                if (f == null) continue;
                int v = f.getValue();
                if (v == 0) { hasEmpty = true; continue; }
                if (v < 0 || v > 9) {
                    Logger.debug("Invalid value detected in box " + box + ": " + v);
                    return 2;
                }
                if (seen[v]) {
                    Logger.debug("Duplicate detected in box " + box + ": " + v);
                    return 2;
                }
                seen[v] = true;
            }
        }

        if (hasEmpty) {
            Logger.debug("Grid not yet solved, empty fields exist.");
            return 0;
        } else {
            Logger.debug("Grid fully solved, no conflicts found.");
            return 1;
        }
    }

    public ArrayList<IRule> getRules() {
        return this.rules;
    }
}
