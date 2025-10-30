package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

/**
 * Implementiert die Sudoku-Strategie Basic Elimination.
 *
 * <p>Für jedes gelöste Feld werden die entsprechenden Werte aus allen anderen Feldern
 * in derselben Zeile, Spalte und Box entfernt.
 *
 * <p>Die Implementierung folgt dem Prinzip der Single Responsibility (jede Regel
 * ist in einer eigenen Klasse gekapselt) und wurde im Rahmen des Test-First-Ansatzes entwickelt.
 * Alle zugehörigen Unit-Tests befinden sich in {@code BasicEliminationRuleTest}.
 */

public class BasicEliminationRule implements IRule {

    /**
     * Wendet die Basic Elimination Regel auf das gegebene Sudoku-Grid an.
     *
     * <p>Es werden alle neun Zeilen, Spalten und Boxen überprüft.
     * Sobald ein Feld als gelöst identifiziert wird, wird dessen Kandidat
     * aus allen anderen Feldern der entsprechenden Gruppe entfernt.
     *
     * @param grid das Sudoku-Grid, auf dem die Regel angewendet wird
     * @return die Gesamtanzahl der Kandidaten, die erfolgreich entfernt wurden
     */

    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ BasicEliminationRule: apply() ------");
        Logger.methodCall("------ BasicEliminationRule: apply() ------");
        int changesMade = 0;  //Zähler der änderungen.

        // Durch jedes Feld Iterieren.
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                Field currentField = grid.getField(row, col);

                // Prüfen, ob Feld gelöst.
                if (currentField != null && currentField.showCandidates().size() == 1 && currentField.getValue() != 0) {
                    //Wert des feldes holen.
                    int valueToRemove = currentField.getValue();

                    // Kandidaten entfernen.

                    // In derselben Zeile.
                    for (Field fieldInRow : grid.getRow(row)) {
                        if (fieldInRow != currentField) {
                            if (fieldInRow.removeCandidate(valueToRemove)) {
                                changesMade++;
                                counter.addRuleCount(1);
                            }
                        }
                    }
                    // In derselben Spalte.
                    for (Field fieldInCol : grid.getColumn(col)) {
                        if (fieldInCol != currentField) { // Kandidaten dürfen nicht im gelösten Feld entfernt werden.
                            if (fieldInCol.removeCandidate(valueToRemove)) {
                                changesMade++;
                                counter.addRuleCount(1);
                            }
                        }
                    }
                    // Im selben Block.
                    int blockIndex = grid.calculateBox(row, col);
                    for (Field fieldInBlock : grid.getNineBox(blockIndex)) {
                        if (fieldInBlock != currentField) { // Kandidaten dürfen nicht im gelösten Feld entfernt werden.
                            if (fieldInBlock.removeCandidate(valueToRemove)) {
                                changesMade++;
                                counter.addRuleCount(1);
                            }
                        }
                    }
                }
            }
        }
        return changesMade;
    }
}
