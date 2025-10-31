package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * The type Pointing rule.
 * Supporting methods for pointingTripleRule and pointingPairRule
 */
abstract public class PointingRule implements IRule {

    /**
     * to Apply the Rule
     *
     * @param grid for the rule to be applied on
     * @return int with the number of changes made
     */



    abstract public int apply(Grid grid, Stats counter);

    /**
     * Groups fields of a nine-box by their candidates
     *
     * @param nineBox the nine box
     * @return a HashMap with the candidate as key and a list of Fields as value
     */
    protected HashMap<Integer, List<Field>> sortFieldsByCandidate(Field[] nineBox){
        Logger.methodCall("------ PointingRule: sortFieldsByCandidate() ------");
        HashMap<Integer, List<Field>> fieldsSortedByCandidate = new HashMap<>();

        for (int j = 0; j < nineBox.length; j++) {
            //Loop through Fields of NineBox
            Field currentField = nineBox[j];
            List<Integer> candidates = currentField.showCandidates();
            for (int k = 0; k < candidates.size(); k++) {
                //Loop through Candidates of Field
                int currentCandidate = candidates.get(k);
                // Add Field to the correct candidate list in the HashMap
                if (fieldsSortedByCandidate.containsKey(currentCandidate)) {
                    fieldsSortedByCandidate.get(currentCandidate).add(currentField);
                }
                // If candidate is not in the HashMap yet, create a new list and add the Field
                else {
                    List<Field> newFieldArray = new ArrayList<>();
                    newFieldArray.add(currentField);
                    fieldsSortedByCandidate.put(currentCandidate, newFieldArray);
                }
            }
        }

        return fieldsSortedByCandidate;
    }


    /**
     * Remove candidate int.
     * <p>
     * Removes a candidate from a Field array excluding the Fields in the dontRemovelist
     *
     * @param fields     the fields
     * @param candidate  the candidate
     * @param dontRemove the dont remove
     * @return the int
     */
    protected int removeCandidate(Field[] fields, int candidate, List<Field> dontRemove) {
        int ChangesMade = 0;
        for(int i = 0; i < fields.length; i++) {
            // Loop through fields
            Field currentField = fields[i];
            if (dontRemove.contains(currentField)) {
                continue;
            }

            List<Integer> fieldCandidates = currentField.showCandidates();
            // loop through candidates of field
            for (int j = 0; j < fieldCandidates.size(); j++) {
                if (fieldCandidates.get(j) == candidate) {
                    if (currentField.removeCandidate(candidate) == true){
                        ChangesMade++;
                        break;
                    }


                }

            }

        }
        return ChangesMade;


    }


}
