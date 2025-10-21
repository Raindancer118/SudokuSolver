package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.rules.BasicEliminationRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class RulesLawyerTest {

    private String solvedString = "0002123456789456789123789123456234567891567891234891234567345678912678912345912345678 gelöst";

    @Mock
    private Grid mGrid;

    @Mock
    private Stats mStats = new Stats();

    @Mock
    private IRule mRule = new IRule() {
        @Override
        public int apply(Grid grid) {
            return 0;
        }
    };

    private ArrayList<IRule> rules = new ArrayList<IRule>() {{
        add(mRule);
    }};

    @InjectMocks
    private RulesLawyer mRulesLawyer = new RulesLawyer(rules, mGrid, mStats);

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testSolved() {
        final String TARGET_STRING =
                "123456789456789123789123456234567891567891234891234567345678912678912345912345678";

        int[][] vals = fromString81(TARGET_STRING);

        Grid mGrid = mock(Grid.class);
        Stats mStats = mock(Stats.class);
        IRule mRule = mock(IRule.class);

        // Fields + getField
        Field[][] fields = new Field[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Field f = mock(Field.class);
                when(f.getValue()).thenReturn(vals[r][c]);
                fields[r][c] = f;
                when(mGrid.getField(r, c)).thenReturn(f);
            }
        }

        // getNineBox
        for (int box = 0; box < 9; box++) {
            int br = (box / 3) * 3;
            int bc = (box % 3) * 3;
            java.util.List<Field> nine = new java.util.ArrayList<>(9);
            for (int dr = 0; dr < 3; dr++) {
                for (int dc = 0; dc < 3; dc++) {
                    nine.add(fields[br + dr][bc + dc]);
                }
            }
            when(mGrid.getNineBox(box)).thenReturn(nine);
        }

        when(mRule.apply(mGrid)).thenReturn(0);
        when(mGrid.toString()).thenReturn(TARGET_STRING);

        var rules = new java.util.ArrayList<IRule>();
        rules.add(mRule);
        var sut = new RulesLawyer(rules, mGrid, mStats);

        sut.solve();

        verify(mGrid).setStatus(1);
        var captor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(mStats).saveSudoku(captor.capture());
        assertEquals(TARGET_STRING, captor.getValue());
        verify(mRule, atLeastOnce()).apply(mGrid);
    }

    private static int[][] fromString81(String s) {
        int[][] g = new int[9][9];
        for (int i = 0; i < 81; i++) g[i/9][i%9] = s.charAt(i) - '0';
        return g;
    }

}
