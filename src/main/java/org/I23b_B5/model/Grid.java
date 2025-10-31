package org.I23b_B5.model;


import org.I23b_B5.cli.Logger;

/**
 * The type Grid.
 * Manages Sudoku grid and interactions with the grid
 */
public class Grid {
    /**
     * The Sudoku felder.
     */
    private Field[][] sudokuFields;
    /**
     * The Solved.
     */
    private boolean solved;
    /**
     * The Sudoku nr.
     */
    private String sudokuNr;
    /**
     * The Status.
     */
    private String status;

    /**
     * Instantiates a new Grid.
     *
     * @param sudokuNr the sudoku nr
     * @param sudoku   the sudoku
     */
    public Grid(String sudokuNr, String sudoku) {
        Logger.methodCall("------ Grid-Constructor (SudokuNr: " + sudokuNr + ", Sudoku: " + sudoku + " ------");
        this.sudokuNr = sudokuNr;
        String sudokuString = sudoku;
        this.sudokuFields = new Field[9][9];
        //this.sudokuNr = sudoku.substring(0, 4);
        //String sudokuString =  sudoku.substring(4);


        // Füllen des 2D-Arrays mit Field-Objekten
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int stringIndex = (i * 9) + j;
                int currentValue = 0;
                String currentNumber = sudokuString.substring(stringIndex, stringIndex + 1);
                try {
                    currentValue = Integer.parseInt(currentNumber);
                } catch (NumberFormatException e) {
                    currentValue = 0;
                    setStatus(2);
                }
                sudokuFields[i][j] = new Field(i, j, currentValue);
                Logger.debug(stringIndex + " " + currentValue);
            }
        }


    }



    /**
     * Get status string.
     *
     * @return the string
     */
    public String getStatus(){
        Logger.methodCall("------ Grid: getStatus() ------");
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
        Logger.frequentMethodCall("------ Grid: getField(Row: " + row + ", Column: " + column + ") ------");
        return sudokuFields[row][column];
    }

    /**
     * Get row Field Array.
     *
     * @param row the row
     * @return the field [ ]
     */
    public Field[] getRow(int row) {
        Logger.frequentMethodCall("------ Grid: getRow(Row: " + row + ") ------");
        Field[] outputRow = new Field[9];
        for (int i = 0; i < 9; i++) {
            outputRow[i] = sudokuFields[row][i];
        }
        return outputRow;
    }

    /**
     * Get column Field Array.
     *
     * @param column the column
     * @return the field [ ]
     */
    public Field[] getColumn(int column) {
        Logger.frequentMethodCall("------ Grid: getColumn(Row: " + column + ") ------");
        Field[] outputColumn = new Field[9];
        for (int i = 0; i < 9; i++) {
            outputColumn[i] = sudokuFields[i][column];
        }
        return outputColumn;
    }

    /**
     * Get ninebox Field Array.
     *
     * @param boxNumber the box number
     * @return the field [ ]
     */
    public Field[] getNineBox(int boxNumber) {
        Logger.frequentMethodCall("------ Grid: getNineBox(BoxNumber: " + boxNumber + ") ------");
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
                outputNineBox[index] = sudokuFields[startRow + i][startColumn + j];
                index++;
            }
        }


    return outputNineBox;
    }

    /**
     * Check solved boolean.
     * checks if the sudoku for 0s and sets the status
     * @return the boolean
     */
    public Boolean checkSolved() {
        Logger.methodCall("------ Grid: checkSolved() ------");
        if (getStatus() == "fehlerhaft") return true;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                Field currentField = sudokuFields[i][j];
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
     * 0 = nicht gelöst
     * 1 = gelöst
     * 2 = fehlerhaft
     *
     * @param statusCode the status code
     */
    public void setStatus(int statusCode) {
        Logger.methodCall("------ Grid: setStatus(Status: " + statusCode + ") ------");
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
     * Calculates the box number from row and column
     * @param row    the row
     * @param column the column
     * @return the int
     */

    public int calculateBox(int row, int column) {
        Logger.methodCall("------ Grid: calculateBox(Row: " + row + ", Column: " + column + ") ------");
        int boxRow = row / 3;
        int boxColumn = column / 3;
        int boxNumber = boxRow *3 + boxColumn;
        return boxNumber;


    }


    /**
     * get the Sudoku as a String.
     * @return the string
     */
    @Override
    public String toString() {
        Logger.methodCall("------ Grid: toString() ------");

        String outputString = sudokuNr;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                outputString = outputString + sudokuFields[i][j].getValue() ;
            }
        }

        outputString = outputString + " " + status;
        Logger.debug("Grid: toString output: " + outputString);
        return outputString;
    }
}