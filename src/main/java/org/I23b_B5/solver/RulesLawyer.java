package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;

/**
 * The RulesLawyer class is responsible for applying a set of rules to solve a Sudoku puzzle.
 * It manages the solving process, tracks the number of iterations, and updates the puzzle's status.
 */
public class RulesLawyer {

    private ArrayList<IRule> rules; // List of rules to be applied to the Sudoku grid.
    private Grid grid; // The Sudoku grid to be solved.
    private Stats stats; // Statistics object to record solving progress and results.
    private int runs; // Counter for the number of solving iterations.

    /**
     * Constructs a RulesLawyer instance with the specified rules, grid, and statistics.
     *
     * @param rules The list of rules to apply to the Sudoku grid.
     * @param grid  The Sudoku grid to solve.
     * @param stats The statistics object to record solving progress and results.
     */
    public RulesLawyer(ArrayList<IRule> rules, Grid grid, Stats stats) {
        this.rules = rules;
        this.grid = grid;
        this.stats = stats;
    }

    /**
     * Solves the Sudoku puzzle by applying the rules iteratively.
     * Updates the grid's status based on the solving progress.
     */
    public void solve() {
        Logger.debug("------ RulesLawyer: solve() ------");
        final int MAX_RUNS = 20;

        while (true) {
            runs++;
            boolean anyChange = false;

            for (IRule rule : rules) {
                int changes;
                do {
                    changes = rule.apply(grid);
                    if (changes > 0) anyChange = true;
                    Logger.debug("RulesLawyer: solve: Applied rule " + rule.getClass().getSimpleName()
                            + ", changes made: " + changes);
                } while (changes > 0);
            }

            int state = checkSolved();
            switch (state) {
                case 1: // solved
                    Logger.debug("RulesLawyer: solve: Sudoku is solved. Setting Status in Grid.");
                    grid.setStatus(1);
                    stats.recordStatus("gelöst");
                    stats.saveSudoku(grid.toString());
                    return;

                case 2: // invalid
                    Logger.debug("RulesLawyer: solve: Sudoku is invalid. Setting Status in Grid.");
                    grid.setStatus(2);
                    stats.recordStatus("fehlerhaft");
                    return;

                default: // not yet solved
                    if (!anyChange) {
                        Logger.debug("RulesLawyer: solve: No further changes possible, puzzle unsolved -> invalid/unsolvable.");
                        grid.setStatus(2);
                        stats.recordStatus("nicht gelöst");
                        return;
                    }
                    if (runs >= MAX_RUNS) {
                        Logger.debug("RulesLawyer: solve: Maximum runs reached, puzzle still unsolved -> invalid/unsolvable.");
                        grid.setStatus(2);
                        stats.recordStatus("nicht gelöst");
                        return;
                    }
            }
        }
    }

    /**
     * Checks the current state of the Sudoku grid.
     *
     * @return 1 if the grid is solved, 2 if the grid is invalid, or 0 if the grid is not yet solved.
     */
    public int checkSolved() {
        Logger.debug("------ RulesLawyer: checkSolved() ------");

        boolean hasEmpty = false;

        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];

            if (grid.getRow(i) == null) continue;
            for (Field f : grid.getRow(i)) {
                int v = f.getValue();
                if (v == 0) hasEmpty = true;
                else if (rowSeen[v]) return 2;
                else rowSeen[v] = true;
            }
            if (grid.getRow(i) == null) continue;
            for (Field f : grid.getColumn(i)) {
                int v = f.getValue();
                if (v == 0) hasEmpty = true;
                else if (colSeen[v]) return 2;
                else colSeen[v] = true;
            }
        }

        for (int box = 0; box < 9; box++) {
            boolean[] seen = new boolean[10];
            for (Field f : grid.getNineBox(box)) {
                int v = f.getValue();
                if (v == 0) { hasEmpty = true; continue; }
                if (seen[v]) return 2;
                seen[v] = true;
            }
        }

        return hasEmpty ? 0 : 1;
    }

    /**
     * Retrieves the list of rules used by the RulesLawyer.
     *
     * @return The list of rules.
     */
    public ArrayList<IRule> getRules() {
        return this.rules;
    }
}
