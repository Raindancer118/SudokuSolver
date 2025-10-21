package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;

public class RulesLawyer {

    private ArrayList<IRule> rules;
    private Grid grid;
    private Stats stats;

    public RulesLawyer(ArrayList<IRule> rules, Grid grid, Stats stats) {
        this.rules = rules;
        this.grid = grid;
        this.stats = stats;
    }

    public void solve() {
        Logger.debug("------ RulesLawyer: solve() ------");
        for (IRule rule : rules) {
            int changes;
            do {
                changes = rule.apply(grid);
                Logger.debug("RulesLawyer: solve: Applied rule " + rule.getClass().getSimpleName() + ", changes made: " + changes);
            } while (changes > 0);
        }
        int solved = checkSolved();
        switch(solved) {
            case 0: // Not solved
                Logger.debug("RulesLawyer: solve: Sudoku not yet solved, restarting solving process.");
                solve();
                break;
            case 1: // Solved
                Logger.debug("RulesLawyer: solve: Sudoku is solved. Setting Status in Grid.");
                grid.setStatus(1);
                stats.saveSudoku(grid.toString());
                break;
            case 2: // Invalid
                Logger.debug("RulesLawyer: solve: Sudoku is invalid. Setting Status in Grid.");
                grid.setStatus(2);
                break;
        }
    }

    public int checkSolved() {
        return 1;
    }
}
