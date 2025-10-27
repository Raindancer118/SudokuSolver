package org.I23b_B5.rules;

import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Field;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NakedTripleRule implements IRule {

    @Override
    public int apply(Grid grid) {
        int totalChangesMade = 0; // Zähler für die Gesamtzahl der Änderungen

        // Prüfe alle 9 Zeilen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findNakedTriplesInGroup(grid.getRow(i));
        }

        // Prüfe alle 9 Spalten
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findNakedTriplesInGroup(grid.getColumn(i));
        }

        // Prüfe alle 9 Blöcke
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findNakedTriplesInGroup(grid.getNineBox(blockIndex));
            }
        }

        return totalChangesMade; // Gib die Gesamtzahl der Änderungen zurück
    }

    private int findNakedTriplesInGroup(Field[] group) {
        int changesInGroup = 0; // Zähler für Änderungen innerhalb dieser Gruppe
        List<Field> potentialTripleFields = new ArrayList<>(); // Liste für Felder, die potenziell ein Triple bilden könnten.

        // 1. Identifiziere alle Felder in der Gruppe, die genau zwei Kandidaten haben.
        for (Field field : group) {
            // Berücksichtige nur Felder, die noch nicht gelöst sind
            if (field != null && field.getValue() == 0) {
                int size = field.showCandidates().size();
                if (size == 2 || size == 3) {
                    potentialTripleFields.add(field);
                }
            }
        }

        // 2. Wenn es weniger als zwei potenzielle Felder gibt, kann kein Paar existieren.
        if (potentialTripleFields.size() < 3) {
            return 0; // Keine Änderungen in dieser Gruppe möglich
        }

        // 3. Vergleiche alle Kombinationen von drei Feldern aus der Liste.
        for (int i = 0; i < potentialTripleFields.size(); i++) {
            for (int j = i + 1; j < potentialTripleFields.size(); j++) {
                for (int k = j + 1; k < potentialTripleFields.size(); k++) {
                    Field field1 = potentialTripleFields.get(i);
                    Field field2 = potentialTripleFields.get(j);
                    Field field3 = potentialTripleFields.get(k);

                    List<Integer> candidates1 = field1.showCandidates();
                    List<Integer> candidates2 = field2.showCandidates();

                    // Finde die Vereinigungsmenge der Kandidaten dieser drei Felder
                    Set<Integer> unionCandidates = new HashSet<>(field1.showCandidates());
                    unionCandidates.addAll(field2.showCandidates());
                    unionCandidates.addAll(field3.showCandidates());

                    // Prüfe, ob die Vereinigungsmenge exakt drei Kandidaten hat.
                    if (unionCandidates.size() == 3) {
                        // Ein Naked Triple gefunden.
                        Set<Integer> tripleValues = unionCandidates; // Enthält die drei Kandidaten (z. B. {2, 5, 7})

                        // 4. Eliminiere die Kandidaten des Paares aus allen anderen Feldern in der Gruppe.
                        for (Field fieldToClean : group) {
                            // Die Felder des Paares selbst dürfen nicht verändert werden.
                            if (fieldToClean != null && fieldToClean != field1 && fieldToClean != field2 && fieldToClean != field3) {
                                // Versuche, die drei Kandidaten des Triples aus diesem anderen Feld zu entfernen.
                                for (int valueToRemove : tripleValues) {
                                    if (fieldToClean.removeCandidate(valueToRemove)) {
                                        changesInGroup++; // Erhöhe den Zähler nur, wenn das Entfernen erfolgreich war.
                                    }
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
