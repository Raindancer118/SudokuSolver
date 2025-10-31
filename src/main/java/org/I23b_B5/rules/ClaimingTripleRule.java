package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.List;

/**
 * Concrete implementation of the Claiming Rule
 * for cases where a candidate appears exactly three times (a triple) in a row or a column.
 * <p>
 * If three candidate positions for a number are restricted to the same 3x3 box
 * within a row or column, the candidate can be eliminated from the rest of that box.
 * This class inherits common utility methods from {@link AbstractClaimingRule}.
 */
public class ClaimingTripleRule extends AbstractClaimingRule {
    /**
     * Applies the Claiming Triple rule to the entire Sudoku grid.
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
        Logger.ruleCall("------ ClaimingTripleRule: apply() ------");
        Logger.methodCall("------ ClaimingTripleRule: apply() ------");
        int totalChangesMade = 0;
        int applied = 0;

        // check rows
        for (int row = 0; row < 9; row++) {
            Field[] currentRow = grid.getRow(row);
            for (int candidate = 1; candidate <= 9; candidate++) {
                applied++;
                // Use the inherited helper method to find fields with the candidate
                List<Field> candidateFields = findFieldsWithCandidate(currentRow, candidate);

                // Specific logic for Triples: size must be exactly 3
                if (candidateFields.size() == 3) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);
                    Field field3 = candidateFields.get(2);

                    // Check whether all three fields are in the same box
                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());
                    int box3 = grid.calculateBox(field3.getRow(), field3.getColumn());

                    if (box1 == box2 && box1 == box3) {
                        Logger.debug("ClaimingTripleRule: Found claiming triple for candidate " + candidate +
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
                // Use the inherited helper method to find fields with the candidate
                List<Field> candidateFields = findFieldsWithCandidate(currentCol, candidate);

                // Specific logic for Triples: size must be exactly 3
                if (candidateFields.size() == 3) {
                    Field field1 = candidateFields.get(0);
                    Field field2 = candidateFields.get(1);
                    Field field3 = candidateFields.get(2);

                    // Check whether all three fields are in the same box
                    int box1 = grid.calculateBox(field1.getRow(), field1.getColumn());
                    int box2 = grid.calculateBox(field2.getRow(), field2.getColumn());
                    int box3 = grid.calculateBox(field3.getRow(), field3.getColumn());

                    if (box1 == box2 && box1 == box3) {
                        Logger.debug("ClaimingTripleRule: Found claiming triple for candidate " + candidate +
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

        Logger.debug("ClaimingTripleRule: Total changes made = " + totalChangesMade);
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}
