package org.I23b_B5.model;


import org.I23b_B5.cli.Logger;

public class Grid {
    private Field[][] sudokuFelder;
    private boolean solved;
    private String sudokuNr;
    private String status;

    public Grid(String sudokuNr,String sudoku) {
        this.sudokuNr = sudokuNr;
        String sudokuString = sudoku;
        this.sudokuFelder = new Field[9][9];
        //this.sudokuNr = sudoku.substring(0, 4);
        //String sudokuString =  sudoku.substring(4);
        if (sudokuString.length() != 81) {
            throw new IllegalArgumentException("Sudoku muss 81 Zahlen haben");
        }

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int stringIndex = (i*9) + j ;
                String currentNumber = sudokuString.substring(stringIndex,stringIndex+1);
                int currentValue = Integer.parseInt(currentNumber);
                sudokuFelder[i][j] = new Field(i, j, currentValue);
                Logger.debug(stringIndex + " " + currentValue);
            }
        }

    }

    public Field getField(int row, int column){
    return  sudokuFelder[row][column];
    }

    public Field[] getRow(int row){
        Field[] outputRow = new Field[9];
        for (int i = 0; i < 9; i++) {
            outputRow[i] = sudokuFelder[row][i];
        }
        return outputRow;
    }

    public Field[] getColumn(int column){

        Field[] outputColumn = new Field[9];
        for (int i = 0; i < 9; i++) {
            outputColumn[i] = sudokuFelder[i][column];
        }
        return outputColumn;
    }

    public Field[] getNineBox(int boxNumber){
    Field[] outputNineBox = new Field[9];
    int calucalteCache = boxNumber * 3;
    int modResult = calucalteCache % 9;
    int divResult = calucalteCache / 9;
    int startIndex  = (divResult * 27) + modResult;
    int startRow = startIndex / 9;
    int startColumn = startIndex % 9;

    outputNineBox[0] = sudokuFelder[startRow][startColumn];
    outputNineBox[1] = sudokuFelder[startRow][startColumn+1];
    outputNineBox[2] = sudokuFelder[startRow][startColumn+2];
    outputNineBox[3] = sudokuFelder[startRow+1][startColumn];
    outputNineBox[4] = sudokuFelder[startRow+1][startColumn+1];
    outputNineBox[5] = sudokuFelder[startRow+1][startColumn+2];
    outputNineBox[6] = sudokuFelder[startRow+2][startColumn];
    outputNineBox[7] = sudokuFelder[startRow+2][startColumn+1];
    outputNineBox[8] = sudokuFelder[startRow+2][startColumn+2];

    return outputNineBox;
    }

    public Boolean checkSolved(){
        for(int i = 0; i < 9; i++){
            for(int j = 0; j < 9; j++){
                Field currentField = sudokuFelder[i][j];
                if(currentField.getValue() == 0){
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

    public void setStatus(int statusCode){

        switch(statusCode){
            case 0:
                status = "nicht gelöst";
            case 1:
                status = "gelöst";
            case 2:
                status = "fehlerhaft";

        }


    }



    public int calculateBox(int row, int column){
        int boxRow = row / 3;
        int boxColumn = column / 3;
        int boxNumber = boxRow *3 + boxColumn;
        return boxNumber;


    }

    @Override
    public String toString(){

        String outputString = sudokuNr;
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                outputString = outputString + sudokuFelder[i][j].getValue();
            }
        }

        return outputString;
    }
}