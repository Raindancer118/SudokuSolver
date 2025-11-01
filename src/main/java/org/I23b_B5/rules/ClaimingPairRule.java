package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.List;


/**
 * Concrete implementation of the Claiming Rule
 * for cases where a candidate appears exactly twice (a pair) in a row or a column.
 * <p>
 * If two candidate positions for a number are restricted to the same 3x3 box
 * within a row or column, the candidate can be eliminated from the rest of that box.
 * This class inherits common utility methods from {@link AbstractClaimingRule}.
 */
public class ClaimingPairRule extends AbstractClaimingRule {
    /**
     * Applies the Claiming Pair rule to the entire Sudoku grid.
     * <p>
     * This method is called by the solver, applies the rule to the entire grid,
     * and must return the total number of changes made.
     *
     * @param grid The Sudoku grid to which the rule is applied.
     * @param counter The stats object for tracking rule applications.
     * @return The total number of candidates eliminated from the grid.
     */
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ ClaimingPairRule: apply() ------");
        Logger.methodCall("------ ClaimingPairRule: apply() ------");
        int totalChangesMade = 0;
        int applied = 0;

        // check rows
        for (int row = 0; row < 9; row++) {
            Field[] currentRow = grid.getRow(row);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Use the inherited helper method
                List<Field> candidateFields = findFieldsWithCandidate(currentRow, candidate);

                // Specific logic for pairs: size == 2
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
                                " in row " + row + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        // Use the inherited helper method to remove
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, row, -1);
                        if (totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        // Check Columns
        for (int col = 0; col < 9; col++) {
            Field[] currentCol = grid.getColumn(col);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Use the inherited helper method
                List<Field> candidateFields = findFieldsWithCandidate(currentCol, candidate);

                // Specific logic for pairs: size == 2
                if (candidateFields.size() == 2) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);

                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());

                    if (box1 == box2) {
                        Logger.debug("ClaimingPairRule: Found claiming pair for candidate " + candidate +
                                " in column " + col + " within box " + box1);
                        Field[] targetBox = grid.getNineBox(box1);
                        // Use the inherited helper method to remove
                        totalChangesMade += removeCandidateFromBox(targetBox, candidate, -1, col);
                        if (totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }

        Logger.debug("ClaimingPairRule: Total changes made = " + totalChangesMade);
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}