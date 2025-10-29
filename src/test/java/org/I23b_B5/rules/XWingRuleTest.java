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
import java.util.List;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class XWingRuleTest {

    @Mock
    private Grid mGrid;
    @Mock
    private Field mField;

    private Field[] preppedField;

    @InjectMocks
    private XWingRule mXWingRule;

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

    @Test
    public void testApply() {
        mXWingRule.apply(mGrid);
    }

}
