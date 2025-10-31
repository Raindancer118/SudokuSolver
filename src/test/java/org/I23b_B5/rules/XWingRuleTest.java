package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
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
public class XWingRuleTest {

    @Mock
    private Grid mGrid;
    @Mock
    private Field mField;

    private Field[][] mockFields;

    @Mock
    private Stats mStats;

    @InjectMocks
    private XWingRule mXWingRule;

    @BeforeEach
    public void setUp() {
        mockFields = new Field[9][9];

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Field mockField = mock(Field.class);
                when(mockField.getValue()).thenReturn(0);
                when(mockField.showCandidates()).thenReturn(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));
                mockFields[r][c] = mockField;
                when(mGrid.getField(r, c)).thenReturn(mockField);
            }
        }
    }

    @Test
    public void testApply() {
        mXWingRule.apply(mGrid, mStats);
    }

    @Test
    public void eliminatesCandidatesInRows() {
        int r1 = 0, r2 = 2;
        int c1 = 1, c2 = 3;
        int candidate = 1;
        when(mockFields[r1][c1].showCandidates()).thenReturn(Arrays.asList(candidate));
        when(mockFields[r1][c2].showCandidates()).thenReturn(Arrays.asList(candidate));
        when(mockFields[r2][c1].showCandidates()).thenReturn(Arrays.asList(candidate));
        when(mockFields[r2][c2].showCandidates()).thenReturn(Arrays.asList(candidate));
        for (int c = 0; c < 9; c++) {
            if (c != c1 && c != c2) {
                when(mockFields[r1][c].showCandidates()).thenReturn(Arrays.asList(2, 3));
                when(mockFields[r2][c].showCandidates()).thenReturn(Arrays.asList(2, 3));
            }
        }
        int victimRow = 5;
        int victimCol = c1;
        when(mockFields[victimRow][victimCol].showCandidates()).thenReturn(Arrays.asList(candidate, 8, 9));
        mXWingRule.apply(mGrid, mStats);
        verify(mockFields[victimRow][victimCol]).removeCandidate(candidate);
    }

    @Test
    public void eliminatesCandidatesInColumns() {
        int c1 = 0, c2 = 2;
        int r1 = 1, r2 = 3;
        int candidate = 1;
        when(mockFields[r1][c1].showCandidates()).thenReturn(Arrays.asList(candidate));
        when(mockFields[r1][c2].showCandidates()).thenReturn(Arrays.asList(candidate));
        when(mockFields[r2][c1].showCandidates()).thenReturn(Arrays.asList(candidate));
        when(mockFields[r2][c2].showCandidates()).thenReturn(Arrays.asList(candidate));
        for (int r = 0; r < 9; r++) {
            if (r != r1 && r != r2) {
                when(mockFields[r][c1].showCandidates()).thenReturn(Arrays.asList(2, 3));
                when(mockFields[r][c2].showCandidates()).thenReturn(Arrays.asList(2, 3));
            }
        }
        int victimRow = r1;
        int victimCol = 5;
        when(mockFields[victimRow][victimCol].showCandidates()).thenReturn(Arrays.asList(candidate, 8, 9));
        mXWingRule.apply(mGrid, mStats);
        verify(mockFields[victimRow][victimCol]).removeCandidate(candidate);
    }

    @Test
    public void doesNotEliminateCandidatesWithoutXWing() {
        mXWingRule.apply(mGrid, mStats);
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                verify(mockFields[r][c], never()).removeCandidate(anyInt());
            }
        }
    }

    @Test
    public void returnsCorrectChangeCount() {
        int r1 = 0, r2 = 2;
        int c1 = 1, c2 = 3;
        int candidate = 1;
        when(mockFields[r1][c1].showCandidates()).thenReturn(Arrays.asList(candidate)); // (0,1)
        when(mockFields[r1][c2].showCandidates()).thenReturn(Arrays.asList(candidate)); // (0,3)
        when(mockFields[r2][c1].showCandidates()).thenReturn(Arrays.asList(candidate)); // (2,1)
        when(mockFields[r2][c2].showCandidates()).thenReturn(Arrays.asList(candidate)); // (2,3)
        for (int c = 0; c < 9; c++) {
            if (c != c1 && c != c2) {
                when(mockFields[r1][c].showCandidates()).thenReturn(Arrays.asList(2, 3, 4));
                when(mockFields[r2][c].showCandidates()).thenReturn(Arrays.asList(5, 6, 7));
            }
        }
        for (int r = 0; r < 9; r++) {
            if (r != r1 && r != r2) {
                when(mockFields[r][c1].showCandidates()).thenReturn(Arrays.asList(candidate, 5, 8));
                when(mockFields[r][c1].removeCandidate(candidate)).thenReturn(true);
                when(mockFields[r][c2].showCandidates()).thenReturn(Arrays.asList(candidate, 6, 9));
                when(mockFields[r][c2].removeCandidate(candidate)).thenReturn(true);
            }
        }
        int changes = mXWingRule.apply(mGrid, mStats);
        assertEquals(14, changes);
    }
}
