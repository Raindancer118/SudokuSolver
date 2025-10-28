package org.I23b_B5.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class GridTest {

    private Grid gridToTest;

    @BeforeEach
    public void setup() {
        //               SudokuNr.  Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7     Row.8
        // String Sudoku =       "0001 030050000 000195000 008000060 800060000 400800001 000020000 060000280 000419005 000000070";


        //                 Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7     Row.8
        String Sudoku = "030050000 000195000 008000060 800060000 400800001 000020000 060000280 000419005 000000070";
        String sudokuNr = "0001";
        Sudoku = Sudoku.replace(" ", "");
        gridToTest = new Grid(sudokuNr, Sudoku);
    }

    @Test
    public void letterConstructorTest() {
        //               Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7
        String Sudoku = "E30050000 000195000 008000060 800060000 400800001 000020000 060000280 000419005";
        Sudoku = Sudoku.replace(" ", "");
        final String finalSudoku = Sudoku;
        String sudokuNr = "0001";
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Grid(sudokuNr, finalSudoku);
        });

        String expectedMessage = "Sudoku ist fehlerhaft formatiert";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);

    }

    @Test
    public void notValidSudokuTest() {
        //               Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7
        String Sudoku = "330050000 000195000 008000060 800060000 400800001 000020000 060000280 000419005";
        Sudoku = Sudoku.replace(" ", "");
        final String finalSudoku = Sudoku;
        String sudokuNr = "0001";
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Grid(sudokuNr, finalSudoku);
        });

        String expectedMessage = "Sudoku darf nur Zahlen von 0-9 enthalten";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);

    }



    @Test
    public void shortStringConstructorTest() {
        //               Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7
        String Sudoku = "030050000 000195000 008000060 800060000 400800001 000020000 060000280 000419005";
        Sudoku = Sudoku.replace(" ", "");
        final String finalSudoku = Sudoku;
        String sudokuNr = "0001";
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Grid(sudokuNr, finalSudoku);
        });

        String expectedMessage = "Sudoku muss 81 Zahlen haben";
        String actualMessage = exception.getMessage();

        assertEquals(expectedMessage, actualMessage);

    }

    //Test Method that converts to Grid to String
    @Test
    public void toStringTest() {
        String expectedGrid = "0001030050000000195000008000060800060000400800001000020000060000280000419005000000070";
        assertEquals(expectedGrid, gridToTest.toString());
    }


    //Test if the Field objects are created
    @Test
    public void getFieldTest() {
        assertEquals(Field.class, gridToTest.getField(0, 0).getClass());
        assertEquals(0, gridToTest.getField(0, 0).getValue());
        assertEquals(Field.class, gridToTest.getField(0, 1).getClass());
        assertEquals(3, gridToTest.getField(0, 1).getValue());
    }


    // Test if getRow, getColumn, getNineBox output an array with 9 Field elements
    @Test
    public void getMultiOutTest() {
        Field[] getRowOutput = gridToTest.getRow(0);
        Field[] getColumnOutput = gridToTest.getColumn(0);
        Field[] getNineBoxOutput = gridToTest.getNineBox(0);

        assertEquals(9, getRowOutput.length);
        assertEquals(9, getColumnOutput.length);
        assertEquals(9, getNineBoxOutput.length);

        for (int i = 0; i < 9; i++) {
            assertEquals(Field.class, getRowOutput[i].getClass());
            assertEquals(Field.class, getColumnOutput[i].getClass());
            assertEquals(Field.class, getNineBoxOutput[i].getClass());
        }
    }

    // Tests if getRowReturns the Rights fields
    @Test
    public void getRowTest() {
        Field[] Row = gridToTest.getRow(0);

        assertEquals(0, Row[0].getValue());
        assertEquals(3, Row[1].getValue());
        assertEquals(0, Row[2].getValue());
        assertEquals(0, Row[3].getValue());
        assertEquals(5, Row[4].getValue());
        assertEquals(0, Row[5].getValue());
        assertEquals(0, Row[6].getValue());
        assertEquals(0, Row[7].getValue());
        assertEquals(0, Row[8].getValue());

    }

    // Tests if getColumnReturns the Rights fields
    @Test
    public void getColumnTest() {
        Field[] Column = gridToTest.getColumn(0);

        assertEquals(0, Column[0].getValue());
        assertEquals(0, Column[1].getValue());
        assertEquals(0, Column[2].getValue());
        assertEquals(8, Column[3].getValue());
        assertEquals(4, Column[4].getValue());
        assertEquals(0, Column[5].getValue());
        assertEquals(0, Column[6].getValue());
        assertEquals(0, Column[7].getValue());
        assertEquals(0, Column[8].getValue());

    }

    // Tests if getNineBoxReturns the Rights fields
    @Test
    public void getNineBoxTest() {
        Field[] NineBox = gridToTest.getNineBox(0);

        assertEquals(0, NineBox[0].getValue());
        assertEquals(3, NineBox[1].getValue());
        assertEquals(0, NineBox[2].getValue());
        assertEquals(0, NineBox[3].getValue());
        assertEquals(0, NineBox[4].getValue());
        assertEquals(0, NineBox[5].getValue());
        assertEquals(0, NineBox[6].getValue());
        assertEquals(0, NineBox[7].getValue());
        assertEquals(8, NineBox[8].getValue());

    }

    //Test Method that checks for 0 in the grid
    // Expect outcome: False
    @Test
    public void checkSolvedTest_False() {
        assertFalse(gridToTest.checkSolved());
    }
    //Test Method that checks for 0 in the grid
    // Expect outcome: True
    @Test
    public void checkSolvedTest_True() {
//                       Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7     Row.8
        String Sudoku = "134657928 672195431 958234761 819763542 426879351 785921613 361547289 247419815 593824176";
        String sudokuNr = "0001";
        Sudoku = Sudoku.replace(" ", "");
        Grid gridToTest = new Grid(sudokuNr, Sudoku);
        assertTrue(gridToTest.checkSolved());
    }
    @Test
    public void calculateBox() {

        int returnBox = gridToTest.calculateBox(0, 0);
        assertEquals(0, returnBox);
        returnBox = gridToTest.calculateBox(8, 8);
        assertEquals(8, returnBox);
        returnBox = gridToTest.calculateBox(3, 3);
        assertEquals(4, returnBox);
        returnBox = gridToTest.calculateBox(3, 6);
        assertEquals(5, returnBox);
    }

    @Test
    public void statusTest(){
        gridToTest.setStatus(0);
        assertEquals(gridToTest.getStatus(), "nicht gelöst");
        gridToTest.setStatus(1);
        assertEquals(gridToTest.getStatus(), "gelöst");
        gridToTest.setStatus(2);
        assertEquals(gridToTest.getStatus(), "fehlerhaft");

    }

}
