package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;

import java.util.List;

public class PointingPairRule {

    public int apply(Grid grid) {
        int totalChangesMade = 0; //Zähler der änderungen.
        // 9block druchgehen
        // jedes Feld in eine Map packen mit dem Kandidaten als key. Map besteht aus key: Kandidat und value: Field Arraylist
        // jeden Kandidaten auf 2 felder überprüfen und dann auf identische reihe oder feld. (2 als variable setzten und eine PontingRule klasse bauen die dann an Pair und Triple erbt).
        // den Kandidaten aus der Reihe/Spalte entfernen.


        return totalChangesMade;
    }
    private void removeCandidate(Field[] fields, int candidate) {
        for(int i = 0; i < fields.length; i++) {
            Field currentField = fields[i];
            List<Integer> fieldCandidates = currentField.showCandidates();
            for (int j = 0; j < fieldCandidates.size(); j++) {
                if (fieldCandidates.get(j) == candidate) {
                    currentField.removeCandidate(j);
                    break;
                }

            }

        }


    }


}
