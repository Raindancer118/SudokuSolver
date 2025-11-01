package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.List;


/**
 * Konkrete Implementierung der Claiming Pair Rule
 *
 * <p>Diese Regel wird angewendet, wenn ein Kandidat auf genau **zwei Felder** (ein Paar) innerhalb einer
 * Zeile oder einer Spalte beschränkt ist, und beide Felder innerhalb derselben 3x3-Box liegen.
 * Dieses Muster garantiert, dass der Kandidat in einem dieser beiden Felder platziert werden muss,
 * wodurch der Kandidat sicher aus allen anderen Feldern innerhalb dieser 3x3-Box eliminiert werden kann.
 *
 * <p>Die Implementierung durchsucht zuerst Zeilen, dann Spalten. Sie nutzt die geerbten Hilfsmethoden
 * von {@link AbstractClaimingRule}, insbesondere {@code findFieldsWithCandidate} (Prüfung auf Größe == 2)
 * und {@code removeCandidateFromBox} für die Eliminierung.
 *
 * <p>Wie alle Regeln, die das {@link IRule}-Interface implementieren, wird die Regel vom
 * {@code RulesLawyer} aufgerufen und kehrt sofort nach der ersten erfolgreichen Kandidateneliminierung
 * zurück, um die Konsistenz des Gitters zu gewährleisten und den Lösungszyklus neu zu starten.
 */
public class ClaimingPairRule extends AbstractClaimingRule {
    /**
     * Wendet die Claiming Pair rule auf das gesamte Sudoku-Raster an.
     * <p>
     * Diese Methode wird vom Solver aufgerufen,
     * wendet die Regel auf das gesamte Gitter an und muss die Gesamtzahl der vorgenommenen Änderungen zurückgeben.
     * @param grid Das Sudoku-Raster, auf das die Regel angewendet wird.
     * @param counter Das Statistikobjekt zum Nachverfolgen von Regelanwendungen.
     * @return Die Gesamtzahl der Kandidaten, die aus der Startaufstellung ausgeschieden sind.
     */
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ ClaimingPairRule: apply() ------");
        Logger.methodCall("------ ClaimingPairRule: apply() ------");
        int totalChangesMade = 0;
        int applied = 0;

        // Zeilen überprüfen
        for (int row = 0; row < 9; row++) {
            Field[] currentRow = grid.getRow(row);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Verwenden Sie die geerbte Hilfsmethode, um Felder mit dem Kandidaten zu finden
                List<Field> candidateFields = findFieldsWithCandidate(currentRow, candidate);

                // Spezifische Logik für Triples: Die Größe muss genau 2 betragen.
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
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

                // Spezifische Logik für Triples: Die Größe muss genau 2 betragen
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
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

        Logger.debug("ClaimingPairRule: Total changes made = " + totalChangesMade);
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}