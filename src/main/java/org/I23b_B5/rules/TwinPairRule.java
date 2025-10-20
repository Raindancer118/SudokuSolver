package org.I23b_B5.rules;


import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;


public class TwinPairRule implements IRule {

    @Override
    public int apply(Grid grid) {
        int totalChangesMade = 0; // Zähler für die Gesamtzahl der Änderungen

        // Prüfe alle 9 Zeilen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findTwinPairsInGroup(grid.getRow(i));
        }

        // Prüfe alle 9 Spalten
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findTwinPairsInGroup(grid.getColumn(i));
        }

        // Prüfe alle 9 Blöcke
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findTwinPairsInGroup(grid.getNineBox(blockIndex));
            }
        }

        return totalChangesMade; // Gib die Gesamtzahl der Änderungen zurück


        return changesInGroup; // Gib die Anzahl der Änderungen in dieser Gruppe zurück
    }
}
