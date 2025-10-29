package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
/**
 * Unit tests for the XWingRule class, which implements the X-Wing strategy for solving Sudoku puzzles.
 */
public class XWingRuleTest {

    @Mock
    private Grid mGrid; // Mocked Grid object representing the Sudoku grid.
    @Mock
    private Field mField; // Mocked Field object representing a single cell in the Sudoku grid.

    private Field[] preppedField; // Array of mocked Field objects used for test setup.

    @InjectMocks
    private XWingRule mXWingRule; // Instance of XWingRule under test.

    /**
     * Sets up the test environment before each test.
     * Initializes mocked objects and defines their behavior.
     */
    @BeforeEach
    public void setUp() {
        // Always returns 0 as current value.
        preppedField = new Field[9];
        for (int i = 0; i < 9; i++) {
            preppedField[i] = mField;
            when(mField.getValue()).thenReturn(0);
            when(mField.showCandidates()).thenReturn(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));
            when(mField.removeCandidate(1)).thenReturn(true);
        }
        // Mocking Behavior
        for (int i = 0; i < 9; i++) {
            when(mGrid.getRow(i)).thenReturn(preppedField);
        }
        for (int i = 0; i < 9; i++) {
            when(mGrid.getColumn(i)).thenReturn(preppedField);
        }
        // For testing findXWingInRows & findXWingInColumns
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                when(mGrid.getField(i, j)).thenReturn(preppedField[0]);
            }
        }
    }

    /**
     * Tests the apply method of the XWingRule class.
     * Verifies that the method executes without errors.
     */
    @Test
    public void testApply() {
        mXWingRule.apply(mGrid);
    }

    /**
     * Verifies that the X-Wing strategy eliminates candidates correctly in rows.
     */
    @Test
    public void eliminatesCandidatesInRows() {
        when(mGrid.getRow(0)).thenReturn(preppedField);
        when(mGrid.getRow(1)).thenReturn(preppedField);
        when(mField.showCandidates()).thenReturn(Arrays.asList(2));
        mXWingRule.apply(mGrid);
        verify(mField, atLeastOnce()).removeCandidate(1);
    }

    /**
     * Verifies that the X-Wing strategy eliminates candidates correctly in columns.
     */
    @Test
    public void eliminatesCandidatesInColumns() {
        when(mGrid.getColumn(0)).thenReturn(preppedField);
        when(mGrid.getColumn(1)).thenReturn(preppedField);
        when(mField.showCandidates()).thenReturn(Arrays.asList(2));
        mXWingRule.apply(mGrid);
        verify(mField, atLeastOnce()).removeCandidate(1);
    }

    /**
     * Ensures no candidates are removed when no X-Wing pattern is found.
     */
    @Test
    public void doesNotEliminateCandidatesWithoutXWing() {
        when(mField.showCandidates()).thenReturn(Arrays.asList(2));
        mXWingRule.apply(mGrid);
        verify(mField, never()).removeCandidate(anyInt());
    }

    /**
     * Verifies that the apply method returns the correct number of changes made.
     */
    @Test
    public void returnsCorrectChangeCount() {
        when(mField.showCandidates()).thenReturn(Arrays.asList(2));
        when(mField.removeCandidate(1)).thenReturn(true);
        int changes = mXWingRule.apply(mGrid);
        assertEquals(9, changes);
    }
}
