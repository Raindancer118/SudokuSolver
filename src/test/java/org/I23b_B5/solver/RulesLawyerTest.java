package org.I23b_B5.solver;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the `RulesLawyer` class, which applies rules to solve Sudoku puzzles.
 */
public class RulesLawyerTest {

    /**
     * Mocked Sudoku grid used for testing.
     */
    private final Grid mGrid = RulesLawyerTestUtil.mockGrid();

    /**
     * Mocked statistics collector.
     */
    @Mock private Stats mStats;

    /**
     * Mocked rule implementation.
     */
    @Mock private IRule mRule;

    /**
     * Mocked field representing a single Sudoku cell.
     */
    @Mock private Field mField;

    /**
     * List of rules to be applied during testing.
     */
    private ArrayList<IRule> rules;

    /**
     * Instance of `RulesLawyer` under test.
     */
    private RulesLawyer mRulesLawyer;

    /**
     * Sets up the test environment by initializing mocks and creating a `RulesLawyer` instance.
     */
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        rules = new ArrayList<>();
        rules.add(mRule);
        mRulesLawyer = new RulesLawyer(rules, mGrid, mStats);
    }

    /**
     * Tests the behavior of the `solve` method when the puzzle cannot be solved and remains unsolved.
     */
    @Test
    public void testSolving_StuckUnsolved() {
        Grid stuckGrid = mock(Grid.class);
        Stats stuckStats = mock(Stats.class);
        IRule stuckRule = mock(IRule.class);
        rules.clear();
        rules.add(stuckRule);
        RulesLawyer stuckLawyer = new RulesLawyer(rules, stuckGrid, stuckStats);

        when(stuckRule.apply(eq(stuckGrid), any(Stats.class))).thenReturn(0);
        when(mField.getValue()).thenReturn(0);
        ArrayList<Field> validRowList = new ArrayList<>(Collections.singletonList(mField));
        Field[] validRowArray = validRowList.toArray(new Field[0]);
        when(stuckGrid.getRow(anyInt())).thenReturn(validRowArray);
        when(stuckGrid.getColumn(anyInt())).thenReturn(validRowArray);
        when(stuckGrid.getNineBox(anyInt())).thenReturn(validRowArray);

        stuckLawyer.solve();

        verify(stuckGrid).setStatus(0);
        verify(stuckStats).recordStatus("nicht gelöst");
        verify(stuckStats, times(1)).saveSudoku(anyString()); // unsolved → not saved
    }

    /**
     * Tests the behavior of the `solve` method when the puzzle becomes invalid during solving.
     */
    @Test
    public void testSolving_FindsInvalidState() {
        Grid invalidGrid = mock(Grid.class);
        Stats invalidStats = mock(Stats.class);
        RulesLawyer invalidLawyer = new RulesLawyer(rules, invalidGrid, invalidStats);

        Field field5 = mock(Field.class);
        when(field5.getValue()).thenReturn(5);
        ArrayList<Field> invalidRowList = new ArrayList<>(Arrays.asList(field5, field5));
        Field[] invalidRowArray = invalidRowList.toArray(new Field[0]);
        when(invalidGrid.getRow(0)).thenReturn(invalidRowArray);

        invalidLawyer.solve();

        verify(invalidGrid).setStatus(2);
        verify(invalidStats).recordStatus("fehlerhaft");
        verify(invalidStats, times(1)).saveSudoku(anyString()); // invalid → saved
    }

    /**
     * Tests the `checkSolved` method for detecting an invalid row with duplicate values.
     */
    @Test
    public void testCheckSolved_InvalidRow() {
        Field field5 = mock(Field.class);
        when(field5.getValue()).thenReturn(5);
        ArrayList<Field> rowWithDupList = new ArrayList<>(Arrays.asList(field5, field5));
        Field[] rowWithDupArray = rowWithDupList.toArray(new Field[0]);
        when(mGrid.getRow(0)).thenReturn(rowWithDupArray);
        assertEquals(2, mRulesLawyer.checkSolved());
    }

    /**
     * Tests the `checkSolved` method for detecting an invalid column with duplicate values.
     */
    @Test
    public void testCheckSolved_InvalidColumn() {
        when(mField.getValue()).thenReturn(1);
        ArrayList<Field> validRowList = new ArrayList<>(Collections.singletonList(mField));
        Field[] validRowArray = validRowList.toArray(new Field[0]);
        when(mGrid.getRow(anyInt())).thenReturn(validRowArray);

        Field field7 = mock(Field.class);
        when(field7.getValue()).thenReturn(7);
        ArrayList<Field> colWithDupList = new ArrayList<>(Arrays.asList(field7, field7));
        Field[] colWithDupArray = colWithDupList.toArray(new Field[0]);
        when(mGrid.getColumn(0)).thenReturn(colWithDupArray);

        assertEquals(2, mRulesLawyer.checkSolved());
    }

    /**
     * Tests the `checkSolved` method for detecting an invalid 3x3 box with duplicate values.
     */
    @Test
    public void testCheckSolved_InvalidBox() {
        when(mField.getValue()).thenReturn(1);
        ArrayList<Field> validListList = new ArrayList<>(Collections.singletonList(mField));
        Field[] validListArray = validListList.toArray(new Field[0]);
        when(mGrid.getRow(anyInt())).thenReturn(validListArray);
        when(mGrid.getColumn(anyInt())).thenReturn(validListArray);

        Field field3 = mock(Field.class);
        when(field3.getValue()).thenReturn(3);
        ArrayList<Field> boxWithDupList = new ArrayList<>(Arrays.asList(field3, field3));
        Field[] boxWithDupArray = boxWithDupList.toArray(new Field[0]);
        when(mGrid.getNineBox(0)).thenReturn(boxWithDupArray);

        assertEquals(2, mRulesLawyer.checkSolved());
    }

    /**
     * Tests the `checkSolved` method for detecting an unsolved puzzle with empty fields.
     */
    @Test
    public void testCheckSolved_Unsolved() {
        Field field1 = mock(Field.class);
        when(field1.getValue()).thenReturn(1);
        Field emptyField = mock(Field.class);
        when(emptyField.getValue()).thenReturn(0);

        ArrayList<Field> validListWithEmptyList = new ArrayList<>(Arrays.asList(field1, emptyField));
        Field[] validListWithEmptyArray = validListWithEmptyList.toArray(new Field[0]);

        when(mGrid.getRow(anyInt())).thenReturn(validListWithEmptyArray);
        when(mGrid.getColumn(anyInt())).thenReturn(validListWithEmptyArray);
        when(mGrid.getNineBox(anyInt())).thenReturn(validListWithEmptyArray);

        assertEquals(0, mRulesLawyer.checkSolved());
    }
}
