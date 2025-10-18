package org.I23b_B5.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


public class GridTest {

    private Grid gridToTest;

    // First 4 are the SudokuNr.
    @BeforeEach
    public void setup() {
        //               SudokuNr.  Row.0     Row.1     Row.2     Row.3     Row.4     Row.5     Row.6     Row.7     Row.8
        //                     0001 001000000 000000000 000000000 000000000 000000000 000000000 000000000 000000000 000000000
        gridToTest = new Grid("0001 001000000 000000000 000000000 000000000 000000000 000000000 000000000 000000000 000000000 ");
    }

    //Test Method that converts to Grid to String
    @Test
    public void toStringTest() {

        String expectedGrid = "0001000000000000000000000000000000000000000000000000000000000000000000000000000000001";
        assertEquals(expectedGrid, gridToTest.toString());
    }


    //Test if the Field objects are created
    @Test
    public void getFieldTest() {
        assertEquals(Field.class, gridToTest.getField(0, 0).getClass());
    }


    // Test if getRow, getColumn, getNineBox output an array with 9 Field elements
    @Test
    public void getMultiOutTest() {
        Field[]  getRowOutput = gridToTest.getRow();
        Field[]  getColumnOutput = gridToTest.getColumn();
        Field[]  getNineBoxOutput = gridToTest.getNineBox();

        assertEquals(9, getRowOutput.length);
        assertEquals(9, getColumnOutput.length);
        assertEquals(9, getNineBoxOutput.length);

        for (int i = 0; i < 9; i++) {
            assertEquals(Field.class, getRowOutput[i].getClass());
            assertEquals(Field.class, getColumnOutput[i].getClass());
            assertEquals(Field.class, getNineBoxOutput[i].getClass());
        }
    }





    //Test Method that checks for 0 in the grid
    // Expect outcome: False
        @Test
        public void checkSolvedTest(){
            assertFalse(gridToTest.checkSolved());
        }





}
