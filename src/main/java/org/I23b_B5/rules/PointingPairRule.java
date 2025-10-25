package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PointingPairRule {

    public int apply(Grid grid) {
        int totalChangesMade = 0; //Zähler der änderungen.
        // 9block druchgehen
        // jedes Feld in eine Map packen mit dem Kandidaten als key. Map besteht aus key: Kandidat und value: Field List
        // jeden Kandidaten auf 2 felder überprüfen und dann auf identische reihe oder feld. (2 als variable setzten und eine PontingRule klasse bauen die dann an Pair und Triple erbt).
        // den Kandidaten aus der Reihe/Spalte entfernen.

        for (int i= 0; i<9; i++) {
            //Loop through all NineBoxes
            Field[] currentNineBox = grid.getNineBox(i);
            HashMap<Integer, List<Field>> fieldsSortedByCandidate = sortFieldsByCandidate(currentNineBox);

            for(int j=1;j<=9;j++){
                //Loop through all candidates of currentNineBox/fieldsSortedByCandidate
                if (fieldsSortedByCandidate.containsKey(j)) {
                    List<Field> fields = fieldsSortedByCandidate.get(j);
                    if(fields.size() == 2){
                        //if a Candidate has 2 fields or if 2 fields have the same candidate
                        Field field1 = fields.get(0);
                        Field field2 = fields.get(1);
                        if(field1.getRow() == field2.getRow()){
                            Field[] fieldsToRemove = grid.getRow(field1.getRow());
                            totalChangesMade+=removeCandidate(fieldsToRemove,j,field1,field2);
                        }
                        if(field1.getColumn() == field2.getColumn()){
                            Field[] fieldsToRemove = grid.getColumn(field1.getColumn());
                            totalChangesMade+=removeCandidate(fieldsToRemove,j,field1,field2);

                        }
                    }
                }

            }


        }



        return totalChangesMade;
    }
    private HashMap<Integer, List<Field>> sortFieldsByCandidate(Field[] nineBox){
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



    private int removeCandidate(Field[] fields, int candidate, Field dontRemove1,  Field dontRemove2) {
        int ChangesMade = 0;
        for(int i = 0; i < fields.length; i++) {
            // Loop through fields
            Field currentField = fields[i];
            if (currentField.equals(dontRemove1) || currentField.equals(dontRemove2)) {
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
