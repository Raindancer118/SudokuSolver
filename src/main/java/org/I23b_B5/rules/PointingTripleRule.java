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
 * The type Pointing triple rule.
 */
public class PointingTripleRule extends PointingRule {
    /**
     * Instantiates a new Pointing triple rule.
     */
    public PointingTripleRule() {
        super();
    }

    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ PointingTripleRule: apply() ------");
        Logger.methodCall("------ PointingTripleRule: apply() ------");
        int totalChangesMade = 0; //Zähler der änderungen.
        //Analog zu PointingPair

        for (int i= 0; i<9; i++) {
            //Loop through all NineBoxes
            Field[] currentNineBox = grid.getNineBox(i);
            HashMap<Integer, List<Field>> fieldsSortedByCandidate = sortFieldsByCandidate(currentNineBox);

            for(int j=1;j<=9;j++){
                //Loop through all candidates of currentNineBox/fieldsSortedByCandidate
                if (fieldsSortedByCandidate.containsKey(j)) {
                    List<Field> fields = fieldsSortedByCandidate.get(j);
                    if(fields.size() == 3){
                        Field field1 = fields.get(0);
                        Field field2 = fields.get(1);
                        Field field3 = fields.get(2);
                        List<Field> dontRemove = new ArrayList<>(Arrays.asList(field1, field2, field3));
                        //if a Candidate has 3 fields or if 3 fields have the same candidate

                        if(field1.getRow() == field2.getRow() && field2.getRow() == field3.getRow() && field1.getRow() == field3.getRow()){
                            Field[] fieldsToRemove = grid.getRow(field1.getRow());
                            totalChangesMade+=removeCandidate(fieldsToRemove,j,dontRemove);
                            counter.addRuleCount(1);
                            return totalChangesMade;
                        }
                        else if(field1.getColumn() == field2.getColumn()  && field2.getColumn() == field3.getColumn() && field1.getColumn() == field3.getColumn()){
                            Field[] fieldsToRemove = grid.getColumn(field1.getColumn());
                            totalChangesMade+=removeCandidate(fieldsToRemove,j,dontRemove);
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
