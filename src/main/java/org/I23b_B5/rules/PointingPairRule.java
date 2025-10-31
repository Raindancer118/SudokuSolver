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
        int totalChangesMade = 0; //Zähler der Änderungen.
        int applied = 0; // Zähler der Regelanwendungen
        // 9block durchgehen
        // jedes Feld in eine Map packen mit dem Kandidaten als key. Map besteht aus key: Kandidat und value: Field List
        // jeden Kandidaten auf 2 felder überprüfen und dann auf identische reihe oder feld. (2 als variable setzten und eine PontingRule klasse bauen die dann an Pair und Triple erbt).
        // den Kandidaten aus der Reihe/Spalte entfernen.


        for (int i = 0; i < 9; i++) {
            //Loop through all NineBoxes
            Field[] currentNineBox = grid.getNineBox(i);
            HashMap<Integer, List<Field>> fieldsSortedByCandidate = sortFieldsByCandidate(currentNineBox);

            for (int j = 1; j <= 9; j++) {
                applied++;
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
                        }
                        else if (field1.getColumn() == field2.getColumn()) {
                            Field[] fieldsToRemove = grid.getColumn(field1.getColumn());
                            totalChangesMade += removeCandidate(fieldsToRemove, j, dontRemove);
                        }
                        if(totalChangesMade > 0){
                            counter.addRuleCount(applied);
                            return totalChangesMade;
                        }
                    }
                }
            }
        }
        counter.addRuleCount(applied);
        return totalChangesMade;
    }
}