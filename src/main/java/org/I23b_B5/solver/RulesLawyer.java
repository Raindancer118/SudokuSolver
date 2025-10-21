package org.I23b_B5.solver;

import org.I23b_B5.model.Grid;

import java.util.ArrayList;

public class RulesLawyer {

    private ArrayList<IRule> rules;
    private Grid grid;

    public RulesLawyer(ArrayList<IRule> rules, Grid grid) {
        this.rules = rules;
        this.grid = grid;
    }

    public void solve() {
    }

    public int checkSolved() {
        return 0;
    }
}
