package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for **Claiming Rules** (e.g., Pointing Pair, Pointing Triple).
 * This class implements IRule and provides
 * common helper methods required by claiming rule implementations.
 */
public abstract class AbstractClaimingRule implements IRule {

    /**
     * The concrete implementation (for Pairs or Triples)
     * must provide the actual rule application logic.
     *
     * @param grid The Sudoku grid to which the rule is applied.
     * @param counter The stats object for tracking rule applications.
     * @return The total number of changes made to the grid.
     */
    @Override
    public abstract int apply(Grid grid, Stats counter);

    /**
     * Finds all unsolved fields within a given group (Row, Column, or Box)
     * that contain a specific candidate.
     * <p>
     * This method is {@code protected} so that inheriting classes can utilize it.
     *
     * @param group An array of {@code Field} objects representing the group to search.
     * @param candidate The candidate number to look for.
     * @return A {@code List} of {@code Field} objects containing the specified candidate.
     */
    protected List<Field> findFieldsWithCandidate(Field[] group, int candidate) {
        Logger.methodCall("------ AbstractClaimingRule: findFieldsWithCandidate() ------");
        List<Field> foundFields = new ArrayList<>();

        if (group == null) {
            return foundFields;
        }

        for (Field field : group) {
            if (field != null && field.getValue() == 0) {
                List<Integer> candidates = field.showCandidates();
                if (candidates != null && candidates.contains(candidate)) {
                    foundFields.add(field);
                }
            }
        }
        return foundFields;
    }

    /**
     * Removes a specific candidate from all fields within a box,
     * **except** those fields that lie in the specified 'claiming' row or column.
     * <p>
     * This method is {@code protected} so that inheriting classes can utilize it.
     *
     * @param boxFields An array of {@code Field} objects representing the box.
     * @param candidate The candidate number to eliminate.
     * @param claimingRow The row index that must be skipped (-1 if no row is claiming).
     * @param claimingCol The column index that must be skipped (-1 if no column is claiming).
     * @return The total number of changes (candidate eliminations) made to the box.
     */
    protected int removeCandidateFromBox(Field[] boxFields, int candidate, int claimingRow, int claimingCol) {
        Logger.methodCall("------ AbstractClaimingRule: removeCandidateFromBox() ------");
        int changesMade = 0;

        // Null-check for the input array
        if (boxFields == null) {
            return 0;
        }

        for (Field field : boxFields) {
            if (field == null) {
                continue;
            }
            // Determine if the field should be skipped because it is part of the claiming line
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

