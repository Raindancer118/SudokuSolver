package org.I23b_B5.model;

import org.I23b_B5.cli.Logger;

/**
 * Die Klasse Grid.
 * Verwaltet das Sudoku-Gitter und die Interaktionen mit dem Gitter.
 * verwendet Field-Objekte für die einzelnen Felder.
 * @author Tobias Pusch
 */
public class Grid {
    /**
     * Die Sudoku-Felder.
     */
    private Field[][] sudokuFields;
    /**
     * Gibt an, ob das Sudoku gelöst ist.
     */
    private boolean solved;
    /**
     * Die Sudoku-Nummer.
     */
    private String sudokuNr;
    /**
     * Der Status.
     */
    private String status;

    /**
     * Erstellt ein neues Grid.
     * Übersetzt den String in ein 2D-Array von Field-Objekten.
     * Wenn das Konvertieren eines Zeichens in eine Zahl fehlschlägt, wird der Status auf "fehlerhaft" gesetzt.
     *
     * @param sudokuNr die Sudoku-Nummer
     * @param sudoku   das Sudoku
     */
    public Grid(String sudokuNr, String sudoku) {
        Logger.methodCall("------ Grid-Konstruktor (SudokuNr: " + sudokuNr + ", Sudoku: " + sudoku + " ------");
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
                // versuch den String in eine Zahl umzuwandeln
                // wenn dieser Fehlschlägt, wird der Status auf fehlerhaft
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
     * Gibt den Status zurück.
     *
     * @return der Status als String
     */
    public String getStatus(){
        Logger.methodCall("------ Grid: getStatus() ------");
        return this.status;
    }

    /**
     * Gibt ein Feld zurück.
     *
     * @param row    die Zeile
     * @param column die Spalte
     * @return das Feld
     */
    public Field getField(int row, int column) {
        Logger.frequentMethodCall("------ Grid: getField(Row: " + row + ", Column: " + column + ") ------");
        return sudokuFields[row][column];
    }

    /**
     * Gibt eine Zeile (als Field-Array) zurück.
     *
     * @param row die Zeile
     * @return das Feld-Array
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
     * Gibt eine Spalte (als Field-Array) zurück.
     *
     * @param column die Spalte
     * @return das Feld-Array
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
     * Gibt ein 3x3-Quadrat (NineBox) als Field-Array zurück.
     *
     * @param boxNumber die Box-Nummer
     * @return das Feld-Array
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
     * Prüft, ob das Sudoku gelöst ist.
     * Überprüft, ob das Sudoku Nullen enthält, und setzt den Status entsprechend.
     * prüft aber nicht auf Fehler.
     *
     * @return true, wenn gelöst; sonst false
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
     * Setzt den Status.
     * Statuscodes:
     * 0 = nicht gelöst
     * 1 = gelöst
     * 2 = fehlerhaft
     *
     * @param statusCode der Statuscode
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
     * Berechnet die Nummer der 3x3-Box (NineBox) anhand von Zeile und Spalte eines Fields.
     *
     * @param row    die Zeile
     * @param column die Spalte
     * @return die Box-Nummer
     */
    public int calculateBox(int row, int column) {
        Logger.methodCall("------ Grid: calculateBox(Row: " + row + ", Column: " + column + ") ------");
        int boxRow = row / 3;
        int boxColumn = column / 3;
        int boxNumber = boxRow * 3 + boxColumn;
        return boxNumber;
    }

    /**
     * Gibt das Sudoku als String zurück.
     *
     * @return der String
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
