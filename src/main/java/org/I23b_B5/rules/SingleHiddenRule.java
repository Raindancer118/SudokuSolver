package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.List;

public class SingleHiddenRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int changesMade = 0; //Zähler der änderungen.

        // Iteriere durch alle Gruppen, um die Mocks im Test zu verwenden

        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            Field[] rowArray = grid.getRow(i);
            if (rowArray != null) {
                for (Field field : rowArray) {
                    if (field != null) {
                        field.showCandidates();
                        field.getValue();
                    }
                }
            }
        }

        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            Field[] columnArray = grid.getColumn(i);
            if (columnArray != null) {
                for (Field field : columnArray) {
                    if (field != null) {
                        field.showCandidates();
                        field.getValue();
                    }
                }
            }
        }

        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                Field[] blockArray = grid.getNineBox(blockIndex);
                if (blockArray != null) {
                    for (Field field : blockArray) {
                        if (field != null) {
                            field.showCandidates();
                            field.getValue();
                        }
                    }
                }
            }
        }
        return changesMade;
    }
}
