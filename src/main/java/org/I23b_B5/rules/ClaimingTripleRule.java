package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.List;

/**
 * Konkrete Umsetzung der ClaimingTripleRule für Fälle,
 * in denen ein Kandidat genau dreimal in einer Zeile oder Spalte vorkommt.
 * <p>
 * Wenn drei Kandidatenpositionen für eine Zahl auf dasselbe 3x3-Feld innerhalb einer Zeile oder Spalte beschränkt sind,
 * kann der Kandidat aus dem Rest dieses Feldes eliminiert werden.
 * Diese Klasse erbt allgemeine Hilfsmethoden von {@link AbstractClaimingRule}.
 */
public class ClaimingTripleRule extends AbstractClaimingRule {
    /**
     * Wendet die ClaimingTripleRule auf das gesamte Sudoku-Raster an.
     * <p>
     * Diese Methode wird vom Solver aufgerufen,
     * wendet die Regel auf das gesamte Gitter an und muss die Gesamtzahl der vorgenommenen Änderungen zurückgeben.
     * @param grid Das Sudoku-Raster, auf das die Regel angewendet wird.
     * @param counter Das Statistikobjekt zum Nachverfolgen von Regelanwendungen.
     * @return Die Gesamtzahl der Kandidaten, die aus der Startaufstellung ausgeschieden sind.
     */
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ ClaimingTripleRule: apply() ------");
        Logger.methodCall("------ ClaimingTripleRule: apply() ------");
        int totalChangesMade = 0;
        int applied = 0;

        // Zeilen überprüfen
        for (int row = 0; row < 9; row++) {
            Field[] currentRow = grid.getRow(row);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Verwenden Sie die geerbte Hilfsmethode, um Felder mit dem Kandidaten zu finden
                List<Field> candidateFields = findFieldsWithCandidate(currentRow, candidate);

                // Spezifische Logik für Triples: Die Größe muss genau 3 betragen.
                if (candidateFields.size() == 3) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);
                    Field field3 = candidateFields.get(2);

                    // Überprüfen Sie, ob alle drei Felder im selben Kästchen sind
                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());
                    int box3 = grid.calculateBox(field3.getRow(), field3.getColumn());

                    if (box1 == box2 && box1 == box3) {
                        Logger.debug("ClaimingTripleRule: Found claiming triple for candidate " + candidate +
                                " in row " + row + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        // Verwenden Sie die geerbte Hilfsmethode zum Entfernen
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, row, -1);
                        if (totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        // Spalten überprüfen
        for (int col = 0; col < 9; col++) {
            Field[] currentCol = grid.getColumn(col);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Verwenden Sie die geerbte Hilfsmethode, um Felder mit dem Kandidaten zu finden
                List<Field> candidateFields = findFieldsWithCandidate(currentCol, candidate);

                // Spezifische Logik für Triples: Die Größe muss genau 3 betragen
                if (candidateFields.size() == 3) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);
                    Field field3 = candidateFields.get(2);

                    // Überprüfen Sie, ob alle drei Felder im selben Kästchen sind
                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());
                    int box3 = grid.calculateBox(field3.getRow(), field3.getColumn());

                    if (box1 == box2 && box1 == box3) {
                        Logger.debug("ClaimingTripleRule: Found claiming triple for candidate " + candidate +
                                " in column " + col + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        // Verwenden Sie die geerbte Hilfsmethode zum Entfernen
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, -1, col);
                        if (totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        Logger.debug("ClaimingTripleRule: Total changes made = " + totalChangesMade);
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}
