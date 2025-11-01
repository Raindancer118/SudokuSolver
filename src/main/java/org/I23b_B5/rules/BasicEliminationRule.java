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
 * <p>Die Klasse wird vom {@code RulesLawyer} über das {@link IRule}-Interface aufgerufen
 * und arbeitet unmittelbar auf der Datenstruktur des {@link Grid}. Über das übergebene
 * {@link Stats}-Objekt wird die Anzahl der Regelanwendungen an die {@link Stats}-Klasse
 * weitergereicht. Das Logging erfolgt über die {@link Logger}-Klasse,
 * die Regel- und Methodenaufrufe dokumentiert, um den Lösungsprozess nachvollziehbar zu halten.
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
     * <p>Die Anzahl der Regelanwendungen wird über {@code Stats} erfasst, während
     * die Gesamtanzahl der erfolgreich entfernten Kandidaten als Rückgabewert
     * zurückgegeben wird. Der {@link Logger} dokumentiert zusätzlich alle Aufrufe
     * zu Debug- und Nachverfolgungszwecken.
     *
     * @param grid das Sudoku-Grid, auf dem die Regel angewendet wird
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return die Gesamtanzahl der Kandidaten, die erfolgreich entfernt wurden
     */

    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ BasicEliminationRule: apply() ------");
        Logger.methodCall("------ BasicEliminationRule: apply() ------");
        int totalChangesMade = 0;  //Zähler der Änderungen
        int applied = 0; // Zähler der Regelanwendungen

        // Durch jedes Feld Iterieren
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                applied++; // Regel anwenden hochzählen

                Field currentField = grid.getField(row, col);

                if (currentField != null && currentField.showCandidates().size() == 1 && currentField.getValue() != 0) {
                    int valueToRemove = currentField.getValue();

                    // Alle Nachbarn finden und speichern
                    Set<Field> neighbours = new HashSet<>();
                    neighbours.addAll(Arrays.asList(grid.getRow(row)));
                    neighbours.addAll(Arrays.asList(grid.getColumn(col)));
                    neighbours.addAll(Arrays.asList(grid.getNineBox(grid.calculateBox(row, col))));
                    neighbours.remove(currentField); // Aktuelles Feld entfernen aus Nachbarn

                    // Alle Nachbarn entfernen
                    for (Field neighbour : neighbours) {
                        if (neighbour.removeCandidate(valueToRemove)) {
                            totalChangesMade++;
                        }
                    }
                }
            }
        }
        // Regelanwendungen addieren und Menge der entfernten Kandidaten zurückgeben
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}