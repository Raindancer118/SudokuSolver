package org.I23b_B5.model;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;

public class Field {
     private int row;
     private int column;
     private int value;
     private ArrayList<Integer> candidates;

      public Field(int row, int column, int value) {
    this.row=row;
    this.column=column;
    this.value=value;

    if (value == 0){
        candidates = new ArrayList<Integer>(Arrays.asList(1,2,3,4,5,6,7,8,9));
    }
    else{
    candidates = new ArrayList<Integer>(Arrays.asList(value));
    }

      }

      public int getRow() {
return 10;
      }

    public int getColumn() {
        return 10;

    }
    public int getValue() {
        return 10;

    }
    public ArrayList<Integer> showCandidates() {
        return candidates;

    }

    public boolean removeCandidate(int candidate) {

        return false;
    }

}
