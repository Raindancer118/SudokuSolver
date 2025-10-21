package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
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

    private final Grid mGrid = RulesLawyerTestUtil.mockGrid();

    @Mock
    private Stats mStats;

    @Mock
    private IRule mRule;

    private ArrayList<IRule> rules;
    private RulesLawyer mRulesLawyer;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        rules = new ArrayList<>();
        rules.add(mRule);
        mRulesLawyer = new RulesLawyer(rules, mGrid, mStats);
    }

    @Test
    public void testSolving() {
        // Argument Captor for String:
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        String solvedString = "0002123456789456789123789123456234567891567891234891234567345678912678912345912345678 gelöst";
        mRulesLawyer.solve();
        // Capturing argument for Stats.saveSudoku method
        verify(mStats).saveSudoku(captor.capture());
        Logger.debug("RulesLawyerTest: testSolving: Captured sudoku string: " + captor.getValue());
        assertEquals(solvedString, captor.getValue());
    }
}
