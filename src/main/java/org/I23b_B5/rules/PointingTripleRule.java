package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * Die Klasse PointingTripleRule.
 * <p>
 * Wird ausgelöst, wenn drei Felder innerhalb derselben 3x3-Box (NineBox) denselben Kandidaten haben und sich in derselben Zeile oder Spalte befinden.
 * Sortiert die Felder jeder 3x3-Box in einer Map, wobei der Kandidat der Schlüssel
 * und die Liste der Felder der Wert ist.
 * Wenn ein Kandidat genau drei Felder in der Liste hat, wird überprüft,
 * ob diese Felder in derselben Zeile oder Spalte liegen.
 * Falls ja, wird der Kandidat aus allen anderen Feldern dieser Zeile oder Spalte entfernt.
 * </p>
 * <p>Übersicht des Algorithmus:</p>
 *- Iteriere über alle 3x3-Boxen.
 *- Gruppiere die Felder nach Kandidaten (Map: Kandidat → Liste von Feldern).
 *- Wenn ein Kandidat genau in drei Feldern vorkommt, prüfe, ob sie dieselbe Zeile oder Spalte teilen.
 *- Wenn ja, entferne diesen Kandidaten aus allen anderen Feldern dieser Zeile oder Spalte.
 *@author Tobias Pusch
 */
public class PointingTripleRule extends PointingRule {

    /**
     * {@inheritDoc}
     */
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ PointingTripleRule: apply() ------");
        Logger.methodCall("------ PointingTripleRule: apply() ------");
        int totalChangesMade = 0; // Zähler für die Anzahl der vorgenommenen Änderungen
        int applied = 0; // Zähler, wie oft die Regel angewendet wurde
        // Analog zur PointingPair-Regel

        for (int i = 0; i < 9; i++) {
            // Schleife über alle 3x3-Boxen
            Field[] currentNineBox = grid.getNineBox(i);
            HashMap<Integer, List<Field>> fieldsSortedByCandidate = sortFieldsByCandidate(currentNineBox);

            for (int j = 1; j <= 9; j++) {
                applied++;
                // Schleife über alle Kandidaten der aktuellen 3x3-Box
                if (fieldsSortedByCandidate.containsKey(j)) {
                    List<Field> fields = fieldsSortedByCandidate.get(j);
                    if (fields.size() == 3) {
                        // Setze die drei Felder
                        Field field1 = fields.get(0);
                        Field field2 = fields.get(1);
                        Field field3 = fields.get(2);
                        List<Field> dontRemove = new ArrayList<>(Arrays.asList(field1, field2, field3));

                        // Wenn drei Felder denselben Kandidaten haben und in derselben Zeile liegen
                        if (field1.getRow() == field2.getRow() && field2.getRow() == field3.getRow()) {
                            Field[] fieldsToRemove = grid.getRow(field1.getRow());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                        }
                        // Wenn drei Felder denselben Kandidaten haben und in derselben Spalte liegen
                        else if (field1.getColumn() == field2.getColumn() && field2.getColumn() == field3.getColumn()) {
                            Field[] fieldsToRemove = grid.getColumn(field1.getColumn());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                        }

                        // Wenn Änderungen vorgenommen wurden, erhöhe den Zähler und gib das Ergebnis zurück
                        if (totalChangesMade > 0) {
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }
        // Wenn Änderungen vorgenommen wurden, Statistik aktualisieren und Methode beenden
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}
