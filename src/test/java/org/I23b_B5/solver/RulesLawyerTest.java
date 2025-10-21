package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class RulesLawyerTest {

    private String solvedString = "0002123456789456789123789123456234567891567891234891234567345678912678912345912345678 gelöst";

    @Mock
    private Grid mGrid;

    @Mock
    private Stats mStats = new Stats();

    @Mock
    private IRule mRule = new IRule() {;
        @Override
        public int apply(Grid grid) {
            return 0;
        }
    };

    private ArrayList<IRule> rules = new ArrayList<IRule>() {{
        add(mRule);
    }};

    @InjectMocks
    private RulesLawyer mRulesLawyer = new RulesLawyer(rules, mGrid);

    private void initializeGrid() {
        // Setting up a whole Grid with fields so that testSolving can use it.
        mGrid = new Grid("0002","120406089406089103089103056204060801060801030801030507305070902070902040902040608");
    }


    @Test
    public void testSolving() {
        // Argument Captor for String:
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        mRulesLawyer.solve();
        when(mRule.apply(mGrid)).thenReturn(5);
        when(mRule.apply(mGrid)).thenReturn(0);
        when(mRule.apply(mGrid)).thenReturn(0);
        // Capturing argument for Stats.saveSudoku method
        verify(mStats).saveSudoku(captor.capture());
        Logger.debug("RulesLawyerTest: testSolving: Captured sudoku string: " + captor.getValue());
        assertEquals(solvedString, captor.getValue());
    }
}
