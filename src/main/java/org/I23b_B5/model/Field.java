package org.I23b_B5.model;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Field {
    private int row;
    private int column;
    private int value;
    private ArrayList<Integer> candidates;

    public Field(int row, int column, int value) {
        this.row = row;
        this.column = column;
        this.value = value;

        if (value == 0) {
            candidates = new ArrayList<Integer>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));
        } else {
            candidates = new ArrayList<Integer>(Arrays.asList(value));
        }

    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;

    }

    public int getValue() {
        return value;

    }

    public List<Integer> showCandidates() {
        List<Integer> ReadOnlyCandidates = Collections.unmodifiableList(candidates);
        return ReadOnlyCandidates;

    }

    public boolean removeCandidate(int candidate) {
        if (candidates.contains(candidate) && candidate != value) {
            candidates.remove(Integer.valueOf(candidate));
            if (candidates.size() == 1) {
                this.value = candidates.get(0);
            }
            return true;
        } else {
            return false;
        }

    }

}
