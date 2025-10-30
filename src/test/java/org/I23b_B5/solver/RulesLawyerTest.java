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
 * Unit-Tests für die Klasse RulesLawyer, die Regeln anwendet, um Sudoku-Rätsel zu lösen.
 */
public class RulesLawyerTest {

    private final Grid mGrid = RulesLawyerTestUtil.mockGrid(); // Mocked Sudoku-Grid.

    @Mock
    private Stats mStats; // Mocked Stats-Objekt zur Verfolgung des Fortschritts.

    @Mock
    private IRule mRule; // Mocked Regel zur Simulation der Regelanwendung.

    @Mock
    private Field mField; // Mocked Feld für Tests.

    private ArrayList<IRule> rules; // Liste der Regeln.
    private RulesLawyer mRulesLawyer; // Instanz der zu testenden Klasse.

    /**
     * Initialisiert die Testumgebung, indem Mocks erstellt und die RulesLawyer-Instanz erzeugt wird.
     */
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        rules = new ArrayList<>();
        rules.add(mRule);
        mRulesLawyer = new RulesLawyer(rules, mGrid, mStats);
    }

    /**
     * Testet den Lösungsprozess, wenn das Grid feststeckt und nicht gelöst werden kann.
     * Überprüft, ob der Status des Grids auf "nicht gelöst" gesetzt wird und kein Sudoku gespeichert wird.
     */
    @Test
    public void testSolving_StuckUnsolved() {
        Grid stuckGrid = mock(Grid.class);
        Stats stuckStats = mock(Stats.class);
        IRule stuckRule = mock(IRule.class);
        rules.clear();
        rules.add(stuckRule);
        RulesLawyer stuckLawyer = new RulesLawyer(rules, stuckGrid, stuckStats);
        when(stuckRule.apply(stuckGrid)).thenReturn(0);
        when(mField.getValue()).thenReturn(0);
        ArrayList<Field> validRowList = new ArrayList<>(Collections.singletonList(mField));
        Field[] validRowArray = validRowList.toArray(new Field[0]);
        when(stuckGrid.getRow(anyInt())).thenReturn(validRowArray);
        when(stuckGrid.getColumn(anyInt())).thenReturn(validRowArray);
        when(stuckGrid.getNineBox(anyInt())).thenReturn(validRowArray);
        stuckLawyer.solve();
        verify(stuckGrid).setStatus(2);
        verify(stuckStats).recordStatus("nicht gelöst");
        verify(stuckStats, never()).saveSudoku(anyString());
    }

    /**
     * Testet den Lösungsprozess, wenn das Grid einen ungültigen Zustand enthält.
     * Überprüft, ob der Status des Grids auf "fehlerhaft" gesetzt wird und kein Sudoku gespeichert wird.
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
        verify(invalidStats, never()).saveSudoku(anyString());
    }

    /**
     * Testet die Methode checkSolved, wenn eine Zeile doppelte Werte enthält.
     * Überprüft, ob die Methode den Status für ein ungültiges Grid zurückgibt.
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
     * Testet die Methode checkSolved, wenn eine Spalte doppelte Werte enthält.
     * Überprüft, ob die Methode den Status für ein ungültiges Grid zurückgibt.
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
     * Testet die Methode checkSolved, wenn ein 3x3-Block doppelte Werte enthält.
     * Überprüft, ob die Methode den Status für ein ungültiges Grid zurückgibt.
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
     * Testet die Methode checkSolved, wenn das Grid ungelöst ist und leere Felder enthält.
     * Überprüft, ob die Methode den Status für ein ungelöstes Grid zurückgibt.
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
