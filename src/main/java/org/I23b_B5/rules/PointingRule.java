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
 */
abstract public class PointingRule implements IRule {

    abstract public int apply(Grid grid, Stats counter);

    /**
     * Sort fields by candidate hash map.
     *
     * @param nineBox the nine box
     * @return the hash map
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
                if (fieldsSortedByCandidate.containsKey(currentCandidate)) {
                    fieldsSortedByCandidate.get(currentCandidate).add(currentField);
                }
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
