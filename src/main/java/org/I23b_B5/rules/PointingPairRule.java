package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * The type Pointing pair rule.
 * Triggert when 2 Fields in the same NineBox have the same candidate and are in the same row or column.
 * Sorts the Fields of every NineBox in a Map with the candidate as key and a list of fields as value.
 * If a candidate has 2 fields in the list, it checks if they are in the same row or column.
 * If so, it removes the candidate from all other fields in that row or column.
 */
public class PointingPairRule extends PointingRule {

    /**
     * @inheritDoc
     */


    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ PointingPairRule: apply() ------");
        Logger.methodCall("------ PointingPairRule: apply() ------");
        int totalChangesMade = 0; //counter for Changes made.


        for (int i = 0; i < 9; i++) {
            //Loop through all NineBoxes
            Field[] currentNineBox = grid.getNineBox(i);
            HashMap<Integer, List<Field>> fieldsSortedByCandidate = sortFieldsByCandidate(currentNineBox);

            for (int j = 1; j <= 9; j++) {
                //Loop through all candidates of currentNineBox/fieldsSortedByCandidate
                if (fieldsSortedByCandidate.containsKey(j)) {
                    List<Field> fields = fieldsSortedByCandidate.get(j);
                    if (fields.size() == 2) {
                        //if a Candidate has 2 fields or if 2 fields have the same candidate
                        //setup the 2 Fields
                        Field field1 = fields.get(0);
                        Field field2 = fields.get(1);
                        List<Field> dontRemove = new ArrayList<>(Arrays.asList(field1, field2));
                        if (field1.getRow() == field2.getRow()) {
                            Field[] fieldsToRemove = grid.getRow(field1.getRow());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                            counter.addRuleCount(1);
                            return totalChangesMade;
                        }
                        else if (field1.getColumn() == field2.getColumn()) {
                            Field[] fieldsToRemove = grid.getColumn(field1.getColumn());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                            counter.addRuleCount(2);
                            return totalChangesMade;

                        }
                        else {
                            counter.addRuleCount(2);
                        }
                    }
                }

            }


        }


        return totalChangesMade;
    }
}