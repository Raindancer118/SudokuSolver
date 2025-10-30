package org.I23b_B5.model;

import org.I23b_B5.cli.Logger;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The type Field.
 * used for the Fields of the Sudoku Grid
 */
public class Field {
    /**
     * The Row.
     */
    private int row;
    /**
     * The Column.
     */
    private int column;
    /**
     * The Value.
     */
    private int value;
    /**
     * The Candidates.
     */
    private ArrayList<Integer> candidates;

    /**
     * Instantiates a new Field.
     *
     * @param row    the row
     * @param column the column
     * @param value  the value
     */
    public Field(int row, int column, int value) {
        Logger.methodCall("------ Field-Constructor (Row: " + row + ", Column: " + column + ", Value: " + value + " ------");
        this.row = row;
        this.column = column;
        this.value = value;

        if (value == 0) {
            candidates = new ArrayList<Integer>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));
        } else {
            candidates = new ArrayList<Integer>(Arrays.asList(value));
        }

    }

    /**
     * Gets row.
     *
     * @return the row
     */
    public int getRow() {
        Logger.frequentMethodCall("------ Field: getRow() ------");
        return row;
    }

    /**
     * Gets column.
     *
     * @return the column
     */
    public int getColumn() {
        Logger.frequentMethodCall("------ Field: getColumn() ------");
        return column;

    }

    /**
     * Gets value.
     *
     * @return the value
     */
    public int getValue() {
        Logger.frequentMethodCall("------ Field: getValue() ------");
        return value;

    }

    /**
     * get an unmodifiableList of candidates.
     *
     * @return the list
     */
    public List<Integer> showCandidates() {
        Logger.frequentMethodCall("------ Field: showCandidates() ------");
        List<Integer> ReadOnlyCandidates = Collections.unmodifiableList(candidates);
        return ReadOnlyCandidates;

    }

    /**
     * Remove candidate and get a boolean for success.
     *
     * @param candidate the candidate
     * @return the boolean for successful
     */
    public boolean removeCandidate(int candidate) {
        Logger.frequentMethodCall("------ Field: removeCandidate(Candidate: " + candidate + ") ------");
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
