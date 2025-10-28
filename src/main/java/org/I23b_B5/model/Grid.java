package org.I23b_B5.model;


import org.I23b_B5.cli.Logger;

import java.util.ArrayList;

/**
 * The type Grid.
 * Manages Sudoku grid and interactions with the grid
 */
public class Grid {
    private Field[][] sudokuFelder;
    private boolean solved;
    private String sudokuNr;
    private String status;

    /**
     * Instantiates a new Grid.
     *
     * @param sudokuNr the sudoku nr
     * @param sudoku   the sudoku
     */
    public Grid(String sudokuNr, String sudoku) {
        Logger.debug("------ Grid-Constructor (SudokuNr: " + sudokuNr + ", Sudoku: " + sudoku + " ------");
        this.sudokuNr = sudokuNr;
        String sudokuString = sudoku;
        this.sudokuFelder = new Field[9][9];
        //this.sudokuNr = sudoku.substring(0, 4);
        //String sudokuString =  sudoku.substring(4);
        if (sudokuString.length() != 81) {
            throw new IllegalArgumentException("Sudoku muss 81 Zahlen haben");
        }
        if (!hasOnlyDigits(sudokuString)) {
            throw new IllegalArgumentException("Sudoku darf nur Zahlen von 0-9 enthalten");
        }


        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int stringIndex = (i * 9) + j;
                String currentNumber = sudokuString.substring(stringIndex, stringIndex + 1);
                int currentValue = Integer.parseInt(currentNumber);
                sudokuFelder[i][j] = new Field(i, j, currentValue);
                Logger.debug(stringIndex + " " + currentValue);
            }
        }

        if (!checkSolvable()) {
            throw new IllegalArgumentException("Sudoku ist nicht lösbar");
        }

    }

    private boolean hasOnlyDigits(String sudokuString) {
        for (int i = 0; i < sudokuString.length(); i++) {
            char currentChar = sudokuString.charAt(i);
            if (!Character.isDigit(currentChar)) {
                Logger.error("Sudoku darf nur Zahlen von 0-9 enthalten");
                return false;
            }

        }
        return true;
    }


    private boolean checkSolvable() {
        for (int i = 0; i < 9; i++) {
            Field[] currentNinebox = getNineBox(i);
            Field[] currentRow = getRow(i);
            Field[] currentColumn = getColumn(i);
            ArrayList<Integer> seenInNinebox = new ArrayList<>();
            ArrayList<Integer> seenInRow = new ArrayList<>();
            ArrayList<Integer> seenInColumn = new ArrayList<>();
            for (int j = 0; j < 9; j++) {
                if (seenInNinebox.contains(currentNinebox[j].getValue() ) && currentNinebox[j].getValue() != 0) {
                    return false;
                }
                seenInNinebox.add(currentNinebox[j].getValue());
                if (seenInRow.contains(currentRow[j].getValue()) && currentRow[j].getValue() != 0) {
                    return false;
                }
                seenInRow.add(currentRow[j].getValue());
                if (seenInColumn.contains(currentColumn[j].getValue()) && currentColumn[j].getValue() != 0) {
                    return false;
                }
                seenInColumn.add(currentColumn[j].getValue());
            }
            seenInNinebox.clear();
            seenInRow.clear();
            seenInColumn.clear();
        }

    return true;
    }


    /**
     * Get status string.
     *
     * @return the string
     */
    public String getStatus(){
        return this.status;
    }

    /**
     * Gets field.
     *
     * @param row    the row
     * @param column the column
     * @return the field
     */
    public Field getField(int row, int column) {
        Logger.debug("------ Grid: getField(Row: " + row + ", Column: " + column + ") ------");
        return sudokuFelder[row][column];
    }

    /**
     * Get row field [ ].
     *
     * @param row the row
     * @return the field [ ]
     */
    public Field[] getRow(int row) {
        Logger.debug("------ Grid: getRow(Row: " + row + ") ------");
        Field[] outputRow = new Field[9];
        for (int i = 0; i < 9; i++) {
            outputRow[i] = sudokuFelder[row][i];
        }
        return outputRow;
    }

    /**
     * Get column field [ ].
     *
     * @param column the column
     * @return the field [ ]
     */
    public Field[] getColumn(int column) {
        Logger.debug("------ Grid: getColumn(Row: " + column + ") ------");
        Field[] outputColumn = new Field[9];
        for (int i = 0; i < 9; i++) {
            outputColumn[i] = sudokuFelder[i][column];
        }
        return outputColumn;
    }

    /**
     * Get nine box field [ ].
     *
     * @param boxNumber the box number
     * @return the field [ ]
     */
    public Field[] getNineBox(int boxNumber) {
        Logger.debug("------ Grid: getNineBox(BoxNumber: " + boxNumber + ") ------");
        Field[] outputNineBox = new Field[9];
        int calucalteCache = boxNumber * 3;
        int modResult = calucalteCache % 9;
        int divResult = calucalteCache / 9;
        int startIndex = (divResult * 27) + modResult;
        int startRow = startIndex / 9;
        int startColumn = startIndex % 9;

        int index = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                outputNineBox[index] = sudokuFelder[startRow + i][startColumn + j];
                index++;
            }
        }


    return outputNineBox;
    }

    /**
     * Check solved boolean.
     *
     * @return the boolean
     */
    public Boolean checkSolved() {
        Logger.debug("------ Grid: checkSolved() ------");
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Field currentField = sudokuFelder[i][j];
                if (currentField.getValue() == 0) {
                    solved = false;
                    status = "nicht gelöst";
                    return false;
                }
            }
        }
        status = "gelöst";
        solved = true;
        return true;
    }

    /**
     * Sets status.
     *
     * @param statusCode the status code
     */
    public void setStatus(int statusCode) {
        Logger.debug("------ Grid: setStatus(Status: " + statusCode + ") ------");
        switch (statusCode) {
            case 0:
                status = "nicht gelöst";
                break;
            case 1:
                status = "gelöst";
                break;
            case 2:
                status = "fehlerhaft";
                break;

        }


    }


    /**
     * Calculate box int.
     *
     * @param row    the row
     * @param column the column
     * @return the int
     */
    public int calculateBox(int row, int column) {
        Logger.debug("------ Grid: calculateBox(Row: " + row + ", Column: " + column + ") ------");
        int boxRow = row / 3;
        int boxColumn = column / 3;
        int boxNumber = boxRow *3 + boxColumn;
        return boxNumber;


    }

    @Override
    public String toString() {
        Logger.debug("------ Grid: toString() ------");

        String outputString = sudokuNr;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                outputString = outputString + sudokuFelder[i][j].getValue();
            }
        }

        Logger.debug("Grid: toString output: " + outputString);
        return outputString;
    }
}