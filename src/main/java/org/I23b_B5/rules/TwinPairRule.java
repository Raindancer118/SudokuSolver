package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.List;

public class TwinPairRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int changesMade = 0;

        // Iteriere durch alle Gruppen (Reihen, Spalten, Blöcke), um die Stubs zu verwenden
        for (int i = 0; i < 9; i++) {
            // Reihen prüfen
            Field[] row = grid.getRow(i);
            if (row != null) {
                for (Field field : row) {
                    if (field != null) {
                        field.showCandidates();
                    }
                }
            }

            // Spalten prüfen
            Field[] column = grid.getColumn(i);
            if (column != null) {
                for (Field field : column) {
                    if (field != null) {
                        field.showCandidates();
                    }
                }
            }
        }

        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                Field[] block = grid.getNineBox(row, col);
                if (block != null) {
                    for (Field field : block) {
                        if (field != null) {
                            field.showCandidates();
                        }
                    }
                }
            }
        }

        return changesMade;
    }
}
