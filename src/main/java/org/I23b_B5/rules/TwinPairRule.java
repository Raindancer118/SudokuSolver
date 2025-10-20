package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

public class TwinPairRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int changesMade = 0;

        for (int i = 0; i < 9; i++) {
            grid.getRow(i);
        }

        for (int i = 0; i < 9; i++) {
            grid.getColumn(i);
        }

        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                grid.getNineBox(row);
            }
        }
        return changesMade;
    }
}
