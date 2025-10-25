package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class HiddenTripleRule implements IRule {
    @Override
    public int apply(Grid grid) {
        int totalChangesMade = 0; //Zähler der änderungen.

        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenTripleAndIsolateInGroup(grid.getRow(i));
        }
        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenTripleAndIsolateInGroup(grid.getColumn(i));
        }
        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findHiddenTripleAndIsolateInGroup(grid.getNineBox(blockIndex));
            }
        }

        return totalChangesMade;
    }

    private int findHiddenTripleAndIsolateInGroup(Field[] group) {
        int changesInGroup = 0;

        for (int candidate1 = 1; candidate1 <= 7; candidate1++) {
            for (int candidate2 = candidate1 + 1; candidate2 <= 8; candidate2++) {
                for (int candidate3 = candidate2 + 1; candidate3 <= 9; candidate3++) {

                    List<Field> locations1 = new ArrayList<>(); // Felder mit candidate1
                    List<Field> locations2 = new ArrayList<>(); // Felder mit candidate2
                    List<Field> locations3 = new ArrayList<>(); // Felder mit candidate3

                    for (Field field : group) {
                        if (field != null && field.getValue() == 0) {
                            List<Integer> candidates = field.showCandidates();
                            if (candidates.contains(candidate1)) {
                                locations1.add(field);
                            }
                            if (candidates.contains(candidate2)) {
                                locations2.add(field);
                            }
                            if (candidates.contains(candidate3)) {
                                locations3.add(field);
                            }
                        }
                    }
                    if (locations1.size() == 3 && new HashSet<>(locations1).equals(new HashSet<>(locations2)) && new HashSet<>(locations1).equals(new HashSet<>(locations3))) {
                        Field field1 = locations1.get(0);
                        Field field2 = locations1.get(1);
                        Field field3 = locations1.get(2);

                        List<Integer> candidatesIn1 = new ArrayList<>(field1.showCandidates());
                        for (int candi : candidatesIn1) {
                            if (candi != candidate1 && candi != candidate2 && candi != candidate3) {
                                if (field1.removeCandidate(candi)) {
                                    changesInGroup++;
                                }
                            }
                        }
                        List<Integer> candidatesIn2 = new ArrayList<>(field2.showCandidates());
                        for (int candi : candidatesIn2) {
                            if (candi != candidate1 && candi != candidate2 && candi != candidate3) {
                                if (field2.removeCandidate(candi)) {
                                    changesInGroup++;
                                }
                            }
                        }
                        List<Integer> candidatesIn3 = new ArrayList<>(field3.showCandidates());
                        for (int candi : candidatesIn3) {
                            if (candi != candidate1 && candi != candidate2 && candi != candidate3) {
                                if (field3.removeCandidate(candi)) {
                                    changesInGroup++;
                                }
                            }
                        }
                    }
                }
            }
        }
        return changesInGroup;
    }
}
