package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Die abstrakte Klasse PointingRule.
 * Unterstützende Methoden für pointingTripleRule und pointingPairRule.
 * @author Tobias Pusch
 */
abstract public class PointingRule implements IRule {

    /**
     * Wendet die Regel auf das gegebene Sudoku-Gitter an.
     *
     * @param grid das Sudoku-Gitter, auf das die Regel angewendet werden soll
     * @param counter Zähler für Statistiken
     * @return eine ganze Zahl mit der Anzahl der vorgenommenen Änderungen
     */
    abstract public int apply(Grid grid, Stats counter);

    /**
     * Gruppiert die Felder einer 3x3-Box (NineBox) nach ihren Kandidaten.
     *
     * @param nineBox die 3x3-Box
     * @return eine HashMap mit dem Kandidaten als Schlüssel und einer Liste von Feldern die diesen Kandidaten haben als Wert.
     */
    protected HashMap<Integer, List<Field>> sortFieldsByCandidate(Field[] nineBox){
        Logger.methodCall("------ PointingRule: sortFieldsByCandidate() ------");
        HashMap<Integer, List<Field>> fieldsSortedByCandidate = new HashMap<>();

        for (int j = 0; j < nineBox.length; j++) {
            // Schleife über alle Felder der 3x3-Box
            Field currentField = nineBox[j];
            List<Integer> candidates = currentField.showCandidates();
            for (int k = 0; k < candidates.size(); k++) {
                // Schleife über alle Kandidaten des Feldes
                int currentCandidate = candidates.get(k);
                // Füge das Feld der passenden Kandidatenliste in der HashMap hinzu
                if (fieldsSortedByCandidate.containsKey(currentCandidate)) {
                    fieldsSortedByCandidate.get(currentCandidate).add(currentField);
                }
                // Wenn der Kandidat noch nicht in der HashMap existiert, erstelle eine neue Liste und füge das Feld hinzu
                else {
                    List<Field> newFieldArray = new ArrayList<>();
                    newFieldArray.add(currentField);
                    fieldsSortedByCandidate.put(currentCandidate, newFieldArray);
                }
            }
        }

        return fieldsSortedByCandidate;
    }

    /**
     * Entfernt einen Kandidaten aus einem Feld-Array,
     * ausgenommen die Felder, die in der "dontRemove"-Liste stehen.
     *
     * @param fields      die Felder, aus denen Kandidaten entfernt werden sollen
     * @param candidate   der zu entfernende Kandidat
     * @param dontRemove  Liste der Felder, aus denen nicht entfernt werden darf
     * @return die Anzahl der vorgenommenen Änderungen
     */
    protected int removeCandidate(Field[] fields, int candidate, List<Field> dontRemove) {
        int ChangesMade = 0;
        for(int i = 0; i < fields.length; i++) {
            // Schleife über alle Felder
            Field currentField = fields[i];
            if (dontRemove.contains(currentField)) {
                continue;
            }

            List<Integer> fieldCandidates = currentField.showCandidates();
            // Schleife über die Kandidaten des Feldes
            for (int j = 0; j < fieldCandidates.size(); j++) {
                if (fieldCandidates.get(j) == candidate) {
                    if (currentField.removeCandidate(candidate) == true){
                        ChangesMade++;
                        break;
                    }
                }
            }
        }
        return ChangesMade;
    }
}
