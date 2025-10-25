package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.List;

public class ClaimingPairRule implements IRule {

    @Override
    public int apply(Grid grid) {
        Logger.debug("------ ClaimingPairRule: apply() ------");
        int totalChangesMade = 0;

        // 1. Prüfe Zeilen
        for (int row = 0; row < 9; row++) {
            Field[] currentRow = grid.getRow(row);
            // Für jede Ziffer prüfen
            for (int candidate = 1; candidate <= 9; candidate++) {
                List<Field> candidateFields = findFieldsWithCandidate(currentRow, candidate);

                // Prüfe, ob genau ZWEI Felder diesen Kandidaten haben
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    // Prüfe, ob beide Felder in derselben Box liegen
                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        // Claiming-Situation gefunden!
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
                                " in row " + row + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, row, -1); // -1 signalisiert: ignoriere Spalten-Check
                    }
                }
            }
        }

        // 2. Prüfe Spalten
        for (int col = 0; col < 9; col++) {
            Field[] currentCol = grid.getColumn(col);
            // Für jede Ziffer prüfen
            for (int candidate = 1; candidate <= 9; candidate++) {
                List<Field> candidateFields = findFieldsWithCandidate(currentCol, candidate);

                // Prüfe, ob genau ZWEI Felder diesen Kandidaten haben
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    // Prüfe, ob beide Felder in derselben Box liegen
                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        // Claiming-Situation gefunden!
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
                                " in column " + col + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, -1, col); // -1 signalisiert: ignoriere Zeilen-Check
                    }
                }
            }
        }

        Logger.debug("ClaimingPairRule: Total changes made = " + totalChangesMade);
        return totalChangesMade;
    }

    /**
     * Findet alle Felder in einer gegebenen Gruppe (Zeile/Spalte),
     * die einen bestimmten Kandidaten haben und noch nicht gelöst sind.
     */
    private List<Field> findFieldsWithCandidate(Field[] group, int candidate) {
        List<Field> foundFields = new ArrayList<>();
        for (Field field : group) {
            // Nur leere Felder betrachten
            if (field.getValue() == 0) {
                List<Integer> candidates = field.showCandidates();
                if (candidates != null && candidates.contains(candidate)) {
                    foundFields.add(field);
                }
            }
        }
        return foundFields;
    }

    /**
     * Entfernt einen Kandidaten aus allen Feldern einer Box,
     * AUSSER denen, die in der 'claiming' Zeile ODER Spalte liegen.
     *
     * @param boxFields Die Felder der Zielbox.
     * @param candidate Der zu entfernende Kandidat.
     * @param claimingRow Die Zeilennummer, die ausgelassen wird (-1, wenn Spalte geprüft wird).
     * @param claimingCol Die Spaltennummer, die ausgelassen wird (-1, wenn Zeile geprüft wird).
     * @return Die Anzahl der vorgenommenen Änderungen.
     */
    private int removeCandidateFromBox(Field[] boxFields, int candidate, int claimingRow, int claimingCol) {
        int changesMade = 0;
        for (Field field : boxFields) {
            // Überspringe Felder, die in der 'claiming' Zeile ODER Spalte liegen
            boolean skip = (claimingRow != -1 && field.getRow() == claimingRow) ||
                    (claimingCol != -1 && field.getColumn() == claimingCol);

            if (!skip && field.getValue() == 0) {
                // Prüfe, ob das Feld den Kandidaten hat, bevor removeCandidate aufgerufen wird
                List<Integer> currentCandidates = field.showCandidates();
                if (currentCandidates != null && currentCandidates.contains(candidate)) {
                    if (field.removeCandidate(candidate)) {
                        Logger.debug("ClaimingPairRule: Removed candidate " + candidate + " from Field(" +
                                field.getRow() + "," + field.getColumn() + ") in box.");
                        changesMade++;
                    }
                }
            }
        }
        return changesMade;
    }
}