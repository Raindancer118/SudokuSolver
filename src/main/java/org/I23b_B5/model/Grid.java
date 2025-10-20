package org.I23b_B5.model;


public class Grid {
    private Field[][] sudokuFelder;
    private boolean solved;
    private String sudokuNr;
    private GridStatus status;

    public Grid(String sudoku) {
        this.sudokuFelder = new Field[9][9];
        this.sudokuNr = sudoku.substring(0, 4);
        String sudokuString =  sudoku.substring(4);

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                String currentNumber = sudokuString.substring((i+j),(i+j+1));
                int currentValue = Integer.parseInt(currentNumber);
                sudokuFelder[i][j] = new Field(i, j, currentValue);
            }
        }

    }

    public Field getField(int row, int column){
    return  sudokuFelder[row][column];
    }

    public Field[] getRow(int row){
    return null;
    }

    public Field[] getColumn(int column){
return null;
    }

    public Field[] getNineBox(int boxNumber){
return null;
    }

    public Boolean checkSolved(){
return null;
    }

    public int calculateBox(int row, int column){
    return 0;
    }

}