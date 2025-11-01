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
 * Unit-Tests für die Klasse {@link RulesLawyer}.
 *
 * <p>Die Tests prüfen verschiedene Szenarien der Löse-Logik:
 * - Der Fall, dass keine Regel eine Änderung vornimmt und das Rätsel damit ungelöst bleibt.
 * - Der Fall, dass das Gitter während der Verarbeitung inkonsistent/fehlerhaft wird.
 * - Validierungsfälle der Methode {@code checkSolved()} (Duplikate in Zeilen, Spalten, Boxen,
 *   sowie noch leere Felder).</p>
 */
public class RulesLawyerTest {

    /**
     * Ein vorkonfiguriertes, gemocktes Grid für gemeinsame Tests.
     * Das Hilfs-Utility liefert ein Grid mit minimalem Verhalten für Prüfungen.
     */
    private final Grid mGrid = RulesLawyerTestUtil.mockGrid();

    /**
     * Gemocktes Stats-Objekt zur Überprüfung von Status- und Speicheraufrufen.
     */
    @Mock private Stats mStats;

    /**
     * Gemocktes Regel-Interface; wird in einigen Tests als einzige Regel eingesetzt.
     */
    @Mock private IRule mRule;

    /**
     * Gemocktes Field, das einzelne Zellenwerte liefert.
     */
    @Mock private Field mField;

    /**
     * Liste der anzuwendenden Regeln für die {@link RulesLawyer}-Instanz.
     */
    private ArrayList<IRule> rules;

    /**
     * Die zu testende {@link RulesLawyer}-Instanz.
     */
    private RulesLawyer mRulesLawyer;

    /**
     * Initialisiert Mockito-Mocks und erstellt eine {@link RulesLawyer}-Instanz
     * mit einer Regelliste, dem gemockten Grid und dem gemockten Stats-Objekt.
     */
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        rules = new ArrayList<>();
        rules.add(mRule);
        mRulesLawyer = new RulesLawyer(rules, mGrid, mStats);
    }

    /**
     * Testet das Verhalten, wenn keine Regel Änderungen vornimmt und das Puzzle
     * somit "feststeckt" und ungelöst bleibt.
     * <p>
     * Erwartetes Verhalten:
     * - {@code setStatus(0)} auf dem Grid aufgerufen
     * - {@code recordStatus("nicht gelöst")} auf Stats aufgerufen
     * - {@code saveSudoku(...)} genau einmal aufgerufen (Grid wird gespeichert)
     * <p>
     * Hinweise zur Mock-Konfiguration:
     * - Die einzelne Regel gibt 0 Änderungen zurück.
     * - Grid liefert nur Felder mit Wert 0 (leere Felder) für Zeile/Spalte/Box.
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
        verify(stuckStats, times(1)).saveSudoku(anyString());
    }

    /**
     * Testet das Verhalten, wenn während des Lösungsprozesses ein inkonsistenter
     * Zustand (z. B. Duplikat) erkannt wird und das Puzzle als fehlerhaft gilt.
     * <p>
     * Erwartetes Verhalten:
     * - {@code setStatus(2)} auf dem Grid aufgerufen
     * - {@code recordStatus("fehlerhaft")} auf Stats aufgerufen
     * - {@code saveSudoku(...)} genau einmal aufgerufen
     * <p>
     * Hinweise zur Mock-Konfiguration:
     * - Ein Field gibt den Wert 5 zurück und wird in einer Zeile zweimal verwendet,
     *   was eine Duplikat-Erkennung auslösen soll.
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
        verify(invalidStats, times(1)).saveSudoku(anyString());
    }

    /**
     * Prüft {@link RulesLawyer#checkSolved()} auf Erkennung eines Duplikats in einer Zeile.
     * <p>
     * Testaufbau:
     * - Zwei Felder mit dem gleichen Wert (5) in derselben Zeile.
     * Erwartetes Resultat: Rückgabewert 2 (fehlerhaft).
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
     * Prüft {@link RulesLawyer#checkSolved()} auf Erkennung eines Duplikats in einer Spalte.
     * <p>
     * Testaufbau:
     * - Die Zeilen liefern gültige Werte, die Spalte 0 enthält zwei gleiche Werte (7).
     * Erwartetes Resultat: Rückgabewert 2 (fehlerhaft).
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
     * Prüft {@link RulesLawyer#checkSolved()} auf Erkennung eines Duplikats in einem 3x3-Block.
     * <p>
     * Testaufbau:
     * - Zeilen und Spalten sind jeweils gültig; Box 0 enthält zwei gleiche Werte (3).
     * Erwartetes Resultat: Rückgabewert 2 (fehlerhaft).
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
     * Prüft {@link RulesLawyer#checkSolved()} auf Erkennung eines unvollständigen (noch leere Felder)
     * aber ansonsten konfliktfreien Gitters.
     * <p>
     * Testaufbau:
     * - Ein Feld mit Wert 1 und ein leeres Feld (Wert 0) in den Zeilen/Spalten/Boxen.
     * Erwartetes Resultat: Rückgabewert 0 (nicht gelöst, leere Felder vorhanden).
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
