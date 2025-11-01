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
 * Die Klasse PointingPairRule.
 * <p>
 * Wird ausgelöst, wenn zwei Felder innerhalb derselben 3x3-Box (NineBox) denselben Kandidaten enthalten und sich in derselben Zeile oder Spalte befinden.
 * Sortiert die Felder jeder Box in einer Map, bei der der Kandidat der Schlüssel
 * und die Liste der Felder der Wert ist.
 * Wenn ein Kandidat genau zwei Felder in dieser Liste hat, wird geprüft, ob sie sich in derselben Zeile oder Spalte befinden.
 * Falls ja, wird der Kandidat aus allen anderen Feldern dieser Zeile oder Spalte entfernt.
 * </p>
 * <p>Übersicht des Algorithmus:</p>
 *- Iteriere über alle 3x3-Boxen.
 *- Gruppiere die Felder nach Kandidaten (Map: Kandidat → Liste von Feldern).
 *- Wenn ein Kandidat genau in zwei Feldern vorkommt, prüfe, ob sie dieselbe Zeile oder Spalte teilen.
 * Wenn ja, entferne diesen Kandidaten aus allen anderen Feldern dieser Zeile oder Spalte.
 * @author Tobias Pusch
 */

public class PointingPairRule extends PointingRule {

    /**
     * {@inheritDoc}
     */
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ PointingPairRule: apply() ------");
        Logger.methodCall("------ PointingPairRule: apply() ------");

        int totalChangesMade = 0; // Zählt die Anzahl der vorgenommenen Änderungen
        int applied = 0; // Zählt, wie oft die Regel angewendet/geprüft wurde



        for (int i = 0; i < 9; i++) {
            // Schleife über alle 3x3-Boxen (NineBox)
            Field[] currentNineBox = grid.getNineBox(i);
            HashMap<Integer, List<Field>> fieldsSortedByCandidate = sortFieldsByCandidate(currentNineBox);

            for (int j = 1; j <= 9; j++) {
                applied++;
                // Schleife über alle Kandidaten (1–9) der aktuellen 3x3-Box (NineBox)
                if (fieldsSortedByCandidate.containsKey(j)) {
                    List<Field> fields = fieldsSortedByCandidate.get(j);

                    if (fields.size() == 2) {
                        // Wenn ein Kandidat genau in zwei Feldern vorkommt
                        // Diese beiden Felder speichern
                        Field field1 = fields.get(0);
                        Field field2 = fields.get(1);
                        List<Field> dontRemove = new ArrayList<>(Arrays.asList(field1, field2));

                        // Prüfen, ob die Felder in derselben Zeile liegen
                        if (field1.getRow() == field2.getRow()) {
                            Field[] fieldsToRemove = grid.getRow(field1.getRow());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                        }
                        // Prüfen, ob die Felder in derselben Spalte liegen
                        else if (field1.getColumn() == field2.getColumn()) {
                            Field[] fieldsToRemove = grid.getColumn(field1.getColumn());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                        }

                        // Wenn Änderungen vorgenommen wurden, Statistik aktualisieren und Methode beenden
                        if (totalChangesMade > 0) {
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        // Statistik aktualisieren und Gesamtzahl der Änderungen zurückgeben
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}
