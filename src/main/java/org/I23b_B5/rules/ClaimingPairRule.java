package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.List;


/**
 * Konkrete Implementierung der Claiming-Regel für Paare.
 * Erbt von AbstractClaimingRule.
 */
public class ClaimingPairRule extends AbstractClaimingRule {
    // wird vom Solver aufgerufen, wendet die Regel auf das gesamte Sudoku-Gitter (Grid) an
    // und muss die Gesamtanzahl der vorgenommenen Änderungen zurückgeben
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ ClaimingPairRule: apply() ------");
        Logger.methodCall("------ ClaimingPairRule: apply() ------");
        int totalChangesMade = 0;
        int applied = 0;

        // Prüfe Zeilen
        for (int row = 0; row < 9; row++) {
            Field[] currentRow = grid.getRow(row);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Nutze die geerbte Hilfsmethode
                List<Field> candidateFields = findFieldsWithCandidate(currentRow, candidate);

                // Spezifische Logik für Paare: size == 2
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
                                " in row " + row + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        // Nutze die geerbte Hilfsmethode zum Entfernen
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, row, -1);
                        if (totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        // Prüfe Spalten
        for (int col = 0; col < 9; col++) {
            Field[] currentCol = grid.getColumn(col);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Nutze die geerbte Hilfsmethode
                List<Field> candidateFields = findFieldsWithCandidate(currentCol, candidate);

                // Spezifische Logik für Paare: size == 2
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
                                " in column " + col + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        // Nutze die geerbte Hilfsmethode zum Entfernen
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, -1, col);
                        if (totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        Logger.debug("ClaimingPairRule: Total changes made = " + totalChangesMade);
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}