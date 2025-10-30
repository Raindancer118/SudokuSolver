package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Implementiert die Sudoku-Strategie Basic Elimination.
 *
 * <p>Diese Regel durchläuft das gesamte Gitter. Für jedes gefundene gelöste Feld
 * werden die entsprechenden Werte aus allen Nachbarfeldern entfernt.
 *
 * <p>Die Implementierung folgt dem Prinzip der Single Responsibility (jede Regel
 * ist in einer eigenen Klasse gekapselt) und wurde im Rahmen des Test-First-Ansatzes entwickelt.
 * Alle zugehörigen Unit-Tests befinden sich in {@code BasicEliminationRuleTest}.
 */

public class BasicEliminationRule implements IRule {

    /**
     * Wendet die Basic Elimination Regel auf das gegebene Sudoku-Grid an.
     *
     * <p>Die Methode durchläuft jedes der 81 Felder genau einmal, um zu prüfen, ob es gelöst ist,
     * um dann den Kandidaten bei den Nachbarn zu entfernen.
     *
     * @param grid das Sudoku-Grid, auf dem die Regel angewendet wird
     * @param counter Das Zählobjekt für die Regelanwendungen
     * @return die Gesamtanzahl der Kandidaten, die erfolgreich entfernt wurden
     */

    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ BasicEliminationRule: apply() ------");
        Logger.methodCall("------ BasicEliminationRule: apply() ------");
        int totalChangesMade = 0;  //Zähler der Änderungen.
        int applied = 0; // Zähler der Regelanwendungen

        // Durch jedes Feld Iterieren.
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                applied++;

                Field currentField = grid.getField(row, col);

                if (currentField != null && currentField.showCandidates().size() == 1 && currentField.getValue() != 0) {
                    int valueToRemove = currentField.getValue();

                    Set<Field> neighbours = new HashSet<>();
                    neighbours.addAll(Arrays.asList(grid.getRow(row)));
                    neighbours.addAll(Arrays.asList(grid.getColumn(col)));
                    neighbours.addAll(Arrays.asList(grid.getNineBox(grid.calculateBox(row, col))));
                    neighbours.remove(currentField);

                    for (Field neighbour : neighbours) {
                        if (neighbour.removeCandidate(valueToRemove)) {
                            totalChangesMade++;
                        }
                    }
                }
            }
        }
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}