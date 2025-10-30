package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;

/**
 * Implements the solver orchestration by applying a set of rules to a Sudoku grid.
 * The class repeatedly applies each rule until no further changes occur, the puzzle
 * becomes invalid, or it is solved.
 */
public class RulesLawyer {

    /**
     * The list of rules to be applied to the grid.
     */
    private final ArrayList<IRule> rules;

    /**
     * The Sudoku grid being solved.
     */
    private final Grid grid;

    /**
     * Statistics collector for solution metrics and outcomes.
     */
    private final Stats stats;

    /**
     * Counter for how many passes (runs) have been executed.
     */
    private int runs;

    /**
     * Constructs a RulesLawyer with the provided rules, grid and stats collector.
     *
     * @param rules list of rule implementations to apply
     * @param grid  the Sudoku grid to operate on
     * @param stats statistics collector used to record progress and outcome
     */
    public RulesLawyer(ArrayList<IRule> rules, Grid grid, Stats stats) {
        this.rules = rules;
        this.grid = grid;
        this.stats = stats;
    }

    /**
     * Applies the configured rules iteratively to the grid.
     * <p>
     * The method limits the number of overall runs to prevent infinite loops.
     * For each rule it repeatedly applies the rule until it makes no more changes.
     * If any rule makes changes, the outer loop restarts from the first rule.
     * If the grid becomes invalid (conflict detected), the process aborts and
     * the status is recorded as invalid. If no further changes are possible,
     * the method checks whether the puzzle is solved or remains unsolved and
     * records the final status accordingly.
     */
    public void solve() {
        Logger.debug("------ RulesLawyer: solve() ------");
        final int MAX_RUNS = 100;

        while (runs < MAX_RUNS) {
            runs++;
            boolean changeMadeInThisPass = false;

            for (IRule rule : rules) {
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

                        if (checkSolved() == 2) {
                            Logger.error("RulesLawyer: Sudoku became invalid. Aborting.");
                            grid.setStatus(2);
                            stats.recordStatus("fehlerhaft");
                            return;
                        }
                    }
                } while (changes > 0);

                if (totalChangesForRule > 0) {
                    changeMadeInThisPass = true;
                    break;
                }
            }

            if (!changeMadeInThisPass) {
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
                    return;
                } else {
                    Logger.debug("RulesLawyer: No further changes possible, puzzle unsolved.");
                    grid.setStatus(0);
                    stats.recordStatus("nicht gelöst");
                    stats.saveSudoku(grid.toString());
                    return;
                }
            }
        }

        Logger.debug("RulesLawyer: Maximum runs reached, stopping.");
        int finalState = checkSolved();
        if (finalState == 1) {
            grid.setStatus(1);
            stats.recordStatus("gelöst");
        } else if (finalState == 2) {
            grid.setStatus(2);
            stats.recordStatus("fehlerhaft");
        } else {
            grid.setStatus(0);
            stats.recordStatus("nicht gelöst");
        }
        stats.saveSudoku(grid.toString());
    }

    /**
     * Verifies whether the grid is solved, invalid, or still incomplete.
     * <p>
     * The method checks rows, columns and 3x3 boxes for duplicates or invalid values.
     *
     * @return 1 if the grid is fully solved and valid;
     *         2 if the grid contains invalid values or duplicates (invalid);
     *         0 if the grid contains at least one empty field and no conflicts (incomplete).
     */
    public int checkSolved() {
        Logger.debug("------ RulesLawyer: checkSolved() ------");

        boolean hasEmpty = false;

        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];

            Field[] row = grid.getRow(i);
            Field[] col = grid.getColumn(i);

            if (row == null || col == null) continue;

            for (Field f : row) {
                int v = f.getValue();
                if (v == 0) {
                    hasEmpty = true;
                    continue;
                }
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

            for (Field f : col) {
                int v = f.getValue();
                if (v == 0) {
                    hasEmpty = true;
                    continue;
                }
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

        for (int box = 0; box < 9; box++) {
            boolean[] seen = new boolean[10];
            Field[] nine = grid.getNineBox(box);
            if (nine == null) continue;

            for (Field f : nine) {
                int v = f.getValue();
                if (v == 0) {
                    hasEmpty = true;
                    continue;
                }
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

    /**
     * Returns the list of configured rules.
     *
     * @return the list of IRule instances used by this solver
     */
    public ArrayList<IRule> getRules() {
        return this.rules;
    }
}
