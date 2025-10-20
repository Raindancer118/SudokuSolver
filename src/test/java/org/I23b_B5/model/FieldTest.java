package org.I23b_B5.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class FieldTest {

    private Field fieldToTest;


    //------- showCandidates Tests -------

    //Tests whether showCandidates when Initiated without Value Returns the Correct Candidates in the Correct Format.
    //Expect outcome: Values (1,2,3,4,5,6,7,8,9) as a unmodifiableList
    @Test
    void showCandidatesTest_WithoutValue() {
        fieldToTest =  new Field(1,1,0);
        ArrayList<Integer> expectedCandidates = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8,9));
        Collection<Integer> expectedCandidatesView = Collections.unmodifiableList(expectedCandidates);
        assertEquals(expectedCandidatesView, fieldToTest.showCandidates());
    }
    //Tests whether showCandidates when Initiated with Value Returns the Correct Candidates in the Correct Format.
    //Expect outcome: Value (4) as a unmodifiableList
    @Test
    void showCandidatesTest_WithValue() {
        fieldToTest =  new Field(1,1,4);
        ArrayList<Integer> expectedCandidates = new ArrayList<>(Arrays.asList(4));
        Collection<Integer> expectedCandidatesView = Collections.unmodifiableList(expectedCandidates);
        assertEquals(expectedCandidatesView, fieldToTest.showCandidates());
    }


    //------- removeCandidates Tests -------

    //Tests if removeCandidates removes a Candidate.
    //Expect outcome: Value (1,2,3,4,5,6,7,8) as a unmodifiableList
    @Test
    void removeCandidatesTest_WithoutValue() {
        fieldToTest =  new Field(1,1,0);
        assertTrue(fieldToTest.removeCandidate(9));
        ArrayList<Integer> expectedCandidates = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8));
        Collection<Integer> expectedCandidatesView = Collections.unmodifiableList(expectedCandidates);
        assertEquals(expectedCandidatesView, fieldToTest.showCandidates());
    }
    //Tests if removeCandidates deletes the last value in Candidates.
    // Expect outcome: It should not delete he last value in Candidates.
    @Test
    void removeCandidatesTest_WithValue() {
        fieldToTest =  new Field(1,1,4);
        assertFalse(fieldToTest.removeCandidate(4));
        ArrayList<Integer> expectedCandidates = new ArrayList<>(Arrays.asList(4));
        Collection<Integer> expectedCandidatesView = Collections.unmodifiableList(expectedCandidates);
        assertEquals(expectedCandidatesView, fieldToTest.showCandidates());
    }
    // Tries to Remove the same Value twice
    // Expect outcome: the second remove should not have an effect.
    @Test
    void removeCandidatesTest_falseValue() {
        fieldToTest =  new Field(1,1,0);
        assertTrue(fieldToTest.removeCandidate(9));
        assertFalse(fieldToTest.removeCandidate(9));
        ArrayList<Integer> expectedCandidates = new ArrayList<>(Arrays.asList(1,2,3,4,5,6,7,8));
        Collection<Integer> expectedCandidatesView = Collections.unmodifiableList(expectedCandidates);
        assertEquals(expectedCandidatesView, fieldToTest.showCandidates());
    }

    //------- getValue Tests -------

    // Tests the Return value
    // Expect outcome: 0
    @Test
    void getValueTest_WithoutValue() {
        fieldToTest =  new Field(1,1,0);
        assertEquals(0, fieldToTest.getValue());
    }
    // Tests the Return value
    // Expect outcome: 4
    @Test
    void getValueTest_WithValue() {
        fieldToTest =  new Field(1,1,4);
        assertEquals(4, fieldToTest.getValue());
    }
    //------- Other Functionality -------

    // To test Automatic Value setting in case only one Candidate exist.
    // Expect outcome: 1
    @Test
    void automaticSetValueTest() {
        fieldToTest =  new Field(1,1,0);
        fieldToTest.removeCandidate(9);
        fieldToTest.removeCandidate(8);
        fieldToTest.removeCandidate(7);
        fieldToTest.removeCandidate(6);
        fieldToTest.removeCandidate(5);
        fieldToTest.removeCandidate(4);
        fieldToTest.removeCandidate(3);
        fieldToTest.removeCandidate(2);
        assertEquals(1, fieldToTest.getValue());
    }
    //Test getRow Method
    @Test
    void getRowTest() {
        fieldToTest =  new Field(1,1,0);
        assertEquals(1, fieldToTest.getRow());
    }

    //Test getColumn Method
    @Test
    void getColumnTest() {
        fieldToTest =  new Field(1,1,0);
        assertEquals(1, fieldToTest.getColumn());
    }






}
