package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HiddenPairRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int totalChangesMade = 0; //Zähler der änderungen.


        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenPairAndIsolateInGroup(grid.getRow(i));
        }
        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenPairAndIsolateInGroup(grid.getColumn(i));
        }
        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findHiddenPairAndIsolateInGroup(grid.getNineBox(blockIndex));
            }
        }

        return totalChangesMade;
    }

    private int findHiddenPairAndIsolateInGroup(Field[] group) {
        int changesInGroup = 0;

        for (int candidate1 = 1; candidate1 <= 8; candidate1++) {
            for (int candidate2 = candidate1 + 1; candidate2 <= 9; candidate2++) {

                List<Field> locations1 = new ArrayList<>(); // Felder mit candidate1
                List<Field> locations2 = new ArrayList<>(); // Felder mit candidate2

                for (Field field : group) {
                    if (field != null && field.getValue() == 0 && field.showCandidates().contains(candidate1)) {
                        List<Integer> candidates = field.showCandidates();
                        if (candidates.contains(candidate1)) {
                            locations1.add(field);
                        }
                        if (candidates.contains(candidate2)) {
                            locations2.add(field);
                        }
                    }

                }
                if (locations1.size() == 2 && locations1.equals(locations2)) {
                    Field field1 = locations1.get(0);
                    Field field2 = locations1.get(1);

                    List<Integer> candidatesInA = new ArrayList<>(field1.showCandidates());
                    for (int candi : candidatesInA) {
                        if (candi != candidate1 && candi != candidate2) {
                            if(field1.removeCandidate(candi)){
                                changesInGroup++;
                            }
                        }
                    }
                    List<Integer> candidatesInB = new ArrayList<>(field2.showCandidates());
                    for (int candi : candidatesInB) {
                        if (candi != candidate1 && candi != candidate2) {
                            if(field2.removeCandidate(candi)){
                                changesInGroup++;
                            }
                        }
                    }
                }
            }
        }
        return changesInGroup;
    }
}
