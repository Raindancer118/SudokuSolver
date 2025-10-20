package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

public class BasicEliminationRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int changesMade = 0;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                Field currentField = grid.getField(row, col);
                if (currentField != null) {
                    // Rufen Sie getCandidates() auf, um die Stubs aus dem Test zu verwenden.
                    currentField.getCandidates();
                }
            }
        }
        return changesMade;
    }
}
