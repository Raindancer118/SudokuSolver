package org.I23b_B5.rules;


import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Field;


import java.util.ArrayList;
import java.util.List;

public class TwinPairRule implements IRule {

    @Override
    public int apply(Grid grid) {
        int totalChangesMade = 0; // Zähler für die Gesamtzahl der Änderungen

        // Prüfe alle 9 Zeilen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findTwinPairsInGroup(grid.getRow(i));
        }

        // Prüfe alle 9 Spalten
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findTwinPairsInGroup(grid.getColumn(i));
        }

        // Prüfe alle 9 Blöcke
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findTwinPairsInGroup(grid.getNineBox(blockIndex));
            }
        }

        return totalChangesMade; // Gib die Gesamtzahl der Änderungen zurück
    }

    private int findTwinPairsInGroup(Field[] group) {
        int changesInGroup = 0; // Zähler für Änderungen innerhalb dieser Gruppe
        List<Field> potentialPairFields = new ArrayList<>(); // Liste für Felder, die potenziell ein Paar bilden könnten

        // 1. Identifiziere alle Felder in der Gruppe, die genau zwei Kandidaten haben.
        for (Field field : group) {
            // Berücksichtige nur Felder, die noch nicht gelöst sind
            if (field != null && field.showCandidates().size() == 2) {
                potentialPairFields.add(field);
            }
        }

        // 2. Wenn es weniger als zwei potenzielle Felder gibt, kann kein Paar existieren.
        if (potentialPairFields.size() < 2) {
            return 0; // Keine Änderungen in dieser Gruppe möglich
        }

        // 3. Vergleiche die potenziellen Felder paarweise, um ein echtes Twin Pair zu finden.
        for (int i = 0; i < potentialPairFields.size(); i++) {
            for (int j = i + 1; j < potentialPairFields.size(); j++) {
                Field field1 = potentialPairFields.get(i);
                Field field2 = potentialPairFields.get(j);

                ArrayList<Integer> candidates1 = field1.showCandidates();
                ArrayList<Integer> candidates2 = field2.showCandidates();

                // Prüfe, ob beide Felder exakt das gleiche Set von zwei Kandidaten haben.
                if (candidates1.equals(candidates2)) {
                    // Ein Twin Pair gefunden!
                    ArrayList<Integer> pairValues = candidates1; // Enthält die beiden Kandidaten (z. B. {2, 7})

                    // 4. Eliminiere die Kandidaten des Paares aus allen anderen Feldern in der Gruppe.
                    for (Field fieldToClean : group) {
                        // Entscheidend: Die Felder des Paares selbst dürfen nicht verändert werden!
                        if (fieldToClean != null && fieldToClean != field1 && fieldToClean != field2) {
                            // Versuche, beide Kandidaten des Paares aus diesem anderen Feld zu entfernen.
                            for (int valueToRemove : pairValues) {
                                if (fieldToClean.removeCandidate(valueToRemove)) {
                                    changesInGroup++; // Erhöhe den Zähler nur, wenn das Entfernen erfolgreich war.
                                }
                            }
                        }
                    }
                }
            }
        }
        return changesInGroup; // Gib die Anzahl der Änderungen in dieser Gruppe zurück
    }
}