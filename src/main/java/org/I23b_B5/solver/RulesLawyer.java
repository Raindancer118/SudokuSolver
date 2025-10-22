package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;

/**
 * The RulesLawyer class applies a set of rules to solve a Sudoku puzzle.
 * It iteratively applies each rule until no further changes can be made,
 * checking the puzzle's status after each iteration.
 */
public class RulesLawyer {

    private final ArrayList<IRule> rules;
    private final Grid grid;
    private final Stats stats;
    private int runs;

    /**
     * Constructor for RulesLawyer.
     * @param rules The list of rules to be applied.
     * @param grid  The Sudoku grid to be solved.
     * @param stats The Stats object for recording statistics.
     */
    public RulesLawyer(ArrayList<IRule> rules, Grid grid, Stats stats) {
        this.rules = rules;
        this.grid = grid;
        this.stats = stats;
    }

    /**
     * Solves the Sudoku puzzle by applying the rules iteratively.
     * Updates the grid status based on whether the puzzle is solved, invalid, or unsolvable.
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
                    stats.saveSudoku(grid.toString());
                    return;

                case 2: // invalid
                    Logger.debug("RulesLawyer: solve: Sudoku is invalid. Setting Status in Grid.");
                    grid.setStatus(2);
                    return;

                default: // not yet solved
                    if (!anyChange) {
                        Logger.debug("RulesLawyer: solve: No further changes possible, puzzle unsolved -> invalid/unsolvable.");
                        grid.setStatus(2);
                        return;
                    }
                    if (runs >= MAX_RUNS) {
                        Logger.debug("RulesLawyer: solve: Maximum runs reached, puzzle still unsolved -> invalid/unsolvable.");
                        grid.setStatus(2);
                        return;
                    }
            }
        }
    }

    /**
     * Checks if the Sudoku puzzle is solved, invalid, or unsolvable.
     * @return Status code: 1 (solved), 2 (invalid), 0 (not yet solved)
     */
    public int checkSolved() {
        Logger.debug("------ RulesLawyer: checkSolved() ------");
        boolean hasEmpty = false;

        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];

            for (Field f : grid.getRow(i)) {
                int v = f.getValue();
                if (v == 0) hasEmpty = true;
                else if (rowSeen[v]) return 2;
                else rowSeen[v] = true;
            }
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
}
