package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.*;

public class HiddenSingleRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int totalChangesMade = 0; //Zähler der änderungen.

        // Iteriere durch alle Gruppen, um die Mocks im Test zu verwenden

        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenSingleAndIsolateInGroup(grid.getRow(i));
        }
        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenSingleAndIsolateInGroup(grid.getColumn(i));
        }
        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findHiddenSingleAndIsolateInGroup(grid.getNineBox(blockIndex));
            }
        }

        return totalChangesMade;
    }

    private int findHiddenSingleAndIsolateInGroup(Field[] group) {
        int changesInGroup = 0;

        for (int candidate = 1; candidate <= 9; candidate++) {
            Field targetField = null;
            int occurs = 0;

            for (Field field : group) {
                if (field.getValue() == 0 && field.showCandidates().contains(candidate)) {
                    occurs++;
                    targetField = field;
                }
                if (occurs > 1) break;
            }
            if (occurs == 1 && targetField != null) {
                Set<Integer> candidatesToRemove = new HashSet<>(targetField.showCandidates());
                candidatesToRemove.remove(candidate);

                for (int valueToRemove : candidatesToRemove) {
                    if (targetField.removeCandidate(valueToRemove)) {
                        changesInGroup++;
                    }
                }
            }
        }
        return changesInGroup;
    }
}
