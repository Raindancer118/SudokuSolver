package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public abstract class AbstractClaimingRule implements IRule {

    abstract public int apply(Grid grid);


    protected HashMap<Integer, List<Field>> sortFieldsByCandidate(Field[] nineBox) {
        HashMap<Integer, List<Field>> fieldsSortedByCandidate = new HashMap<>();

        for (int j = 0; j < nineBox.length; j++) {
            //Loop through Fields of NineBox
            Field currentField = nineBox[j];
            List<Integer> candidates = currentField.showCandidates();
            for (int k = 0; k < candidates.size(); k++) {
                //Loop through Candidates of Field
                int currentCandidate = candidates.get(k);
                if (fieldsSortedByCandidate.containsKey(currentCandidate)) {
                    fieldsSortedByCandidate.get(currentCandidate).add(currentField);
                } else {
                    List<Field> newFieldArray = new ArrayList<>();
                    newFieldArray.add(currentField);
                    fieldsSortedByCandidate.put(currentCandidate, newFieldArray);
                }
            }
        }

        return fieldsSortedByCandidate;
    }


    protected int removeCandidate(Field[] fields, int candidate, List<Field> dontRemove) {
        int ChangesMade = 0;
        for (int i = 0; i < fields.length; i++) {
            // Loop through fields
            Field currentField = fields[i];
            if (dontRemove.contains(currentField)) {
                continue;
            }

            List<Integer> fieldCandidates = currentField.showCandidates();
            for (int j = 0; j < fieldCandidates.size(); j++) {
                if (fieldCandidates.get(j) == candidate) {
                    if (currentField.removeCandidate(candidate) == true) {
                        ChangesMade++;
                        break;
                    }


                }

            }

        }
        return ChangesMade;


    }
    protected List<Field> findFieldsWithCandidate(Field[] group, int candidate) {
        List<Field> foundFields = new ArrayList<>();
        for (Field field : group) {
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
     * (protected, damit erbende Klassen sie nutzen können)
     */
    protected int removeCandidateFromBox(Field[] boxFields, int candidate, int claimingRow, int claimingCol) {
        int changesMade = 0;
        for (Field field : boxFields) {
            boolean skip = (claimingRow != -1 && field.getRow() == claimingRow) ||
                    (claimingCol != -1 && field.getColumn() == claimingCol);

            if (!skip && field.getValue() == 0) {
                List<Integer> currentCandidates = field.showCandidates();
                if (currentCandidates != null && currentCandidates.contains(candidate)) {
                    if (field.removeCandidate(candidate)) {
                        Logger.debug("AbstractClaimingRule: Removed candidate " + candidate + " from Field(" +
                                field.getRow() + "," + field.getColumn() + ") in box.");
                        changesMade++;
                    }
                }
            }
        }
        return changesMade;
    }
}

