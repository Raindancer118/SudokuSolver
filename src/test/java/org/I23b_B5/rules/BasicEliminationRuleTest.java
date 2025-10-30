package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;

import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/*
 * Diese Testklasse prüft die Implementierung der Basic Elimination Sudoku-Regel gemäß der Sudoku Strategie Basic Elimination.
 * Genutzt wird die Teststruktur Arrange-Act-Assert.
 * Jeder Test prüft genau einen Sachverhalt. Die Klasse folgt der Single Responsibility für Tests.
 * Gemäß der Vorgaben werden Mocks verwendet, um das Verhalten zu simulieren.
 */

@ExtendWith(MockitoExtension.class)
public class BasicEliminationRuleTest {

    // Mock des Grids
    @Mock
    private Grid mockGrid;

    // Mock der Felder.
    @Mock
    private Field solvedField, solvedField2, emptyField1, emptyField2, basicEmptyField;

    // Mock der Stats
    @Mock
    private Stats mockStats;

    // Zu testende Klasse
    @InjectMocks
    private BasicEliminationRule rule;

    /* Test für den positiven Fall: Ein gelöstes Feld existiert in der Zeile und die Regel
     * entfernt dessen Wert erfolgreich als Kandidat bei den Nachbarfeldern.
     */
    @Test
    void apply_WhenSolvedFieldExistsInRow_ShouldRemoveCandidateFromPeers() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(solvedField.getValue()).thenReturn(3);
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(3)));
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 7)));
        when(emptyField2.showCandidates()).thenReturn(new ArrayList<>(List.of(3, 5, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(basicEmptyField);
        when(mockGrid.getField(0,0)).thenReturn(solvedField);
        when(mockGrid.getField(0,1)).thenReturn(emptyField1);
        when(mockGrid.getField(0,2)).thenReturn(emptyField2);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{solvedField, emptyField1, emptyField2});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{basicEmptyField});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{basicEmptyField});

        // Simulieren, dass das Entfernen der Kandidaten erfolgreich ist.
        when(emptyField1.removeCandidate(3)).thenReturn(true);
        when(emptyField2.removeCandidate(3)).thenReturn(true);
        when(basicEmptyField.removeCandidate(anyInt())).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Der Kandidat drei muss aus emptyField1 und emptyField2 entfernt worden sein.
        verify(emptyField1).removeCandidate(3);
        verify(emptyField2).removeCandidate(3);

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die Summe aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Ein gelöstes Feld existiert in der Spalte und die Regel
     * entfernt dessen Wert erfolgreich als Kandidat bei den Nachbarfeldern.
     */
    @Test
    void apply_WhenSolvedFieldExistsInColumn_ShouldRemoveCandidateFromPeers() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(solvedField.getValue()).thenReturn(3);
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(3)));
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 7)));
        when(emptyField2.showCandidates()).thenReturn(new ArrayList<>(List.of(3, 5, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(basicEmptyField);
        when(mockGrid.getField(0,0)).thenReturn(solvedField);
        when(mockGrid.getField(1,0)).thenReturn(emptyField1);
        when(mockGrid.getField(2,0)).thenReturn(emptyField2);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{basicEmptyField});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{solvedField, emptyField1, emptyField2});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{basicEmptyField});

        // Simulieren, dass das Entfernen der Kandidaten erfolgreich ist.
        when(emptyField1.removeCandidate(3)).thenReturn(true);
        when(emptyField2.removeCandidate(3)).thenReturn(true);
        when(basicEmptyField.removeCandidate(anyInt())).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Der Kandidat drei muss aus emptyField1 und emptyField2 entfernt worden sein.
        verify(emptyField1).removeCandidate(3);
        verify(emptyField2).removeCandidate(3);

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die Summe aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Ein gelöstes Feld existiert in der Box und die Regel
     * entfernt dessen Wert erfolgreich als Kandidat bei den Nachbarfeldern.
     */
    @Test
    void apply_WhenSolvedFieldExistsInBox_ShouldRemoveCandidateFromPeers() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(solvedField.getValue()).thenReturn(3);
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(3)));
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 7)));
        when(emptyField2.showCandidates()).thenReturn(new ArrayList<>(List.of(3, 5, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(basicEmptyField);
        when(mockGrid.getField(0,0)).thenReturn(solvedField);
        when(mockGrid.getField(0,1)).thenReturn(emptyField1);
        when(mockGrid.getField(1,0)).thenReturn(emptyField2);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{basicEmptyField});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{basicEmptyField});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{solvedField, emptyField1, emptyField2});

        // Simulieren, dass das Entfernen der Kandidaten erfolgreich ist.
        when(emptyField1.removeCandidate(3)).thenReturn(true);
        when(emptyField2.removeCandidate(3)).thenReturn(true);
        when(basicEmptyField.removeCandidate(anyInt())).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Der Kandidat drei muss aus emptyField1 und emptyField2 entfernt worden sein.
        verify(emptyField1).removeCandidate(3);
        verify(emptyField2).removeCandidate(3);

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die Summe aller erfolgreichen Änderungen melden.");
    }

    /* Test für den negativen Fall: Es gibt keine gelösten Felder.
     * Die Regel muss das erkennen und darf nichts tun.
     */
    @Test
    void apply_WhenNoSolvedFieldsExist_ShouldDoNothing() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(basicEmptyField.showCandidates()).thenReturn(new ArrayList<>(List.of(1,2,3,4,5,6,7,8,9)));
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(basicEmptyField);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Kein Feld darf verändert worden sein.
        verify(basicEmptyField, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Wenn keine gelösten Felder existieren, darf es keine Änderungen geben.");
    }

    /* Test für den Grenzfall: Ein Kandidat soll entfernt werden, ist aber
     * im Nachbarfeld gar nicht mehr vorhanden.
     */
    @Test
    void apply_WhenCandidateAlreadyRemoved_ShouldReportZeroChanges() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(solvedField.getValue()).thenReturn(7);
        when(basicEmptyField.showCandidates()).thenReturn(new ArrayList<>(List.of(1,2,3,4,5,6,7,8,9)));
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(7)));
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 6)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(basicEmptyField);
        when(mockGrid.getField(0, 0)).thenReturn(solvedField);
        when(mockGrid.getField(0, 1)).thenReturn(emptyField1);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{solvedField, emptyField1});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{solvedField});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{solvedField, emptyField1});

        // Simulieren, dass removeCandidate "false" zurückgibt.
        when(emptyField1.removeCandidate(7)).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Regel muss versucht haben sieben aus Field1 zu entfernen.
        verify(emptyField1, atLeastOnce()).removeCandidate(7);

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Die Anzahl muss null sein");
    }

    // Test für den Grenzfall: Mehrere Felder in einer Gruppe sind gelöst und beide Werte müssen entfernt werden.
    @Test
    void apply_WhenMultipleSolvedFieldsInGroup_ShouldProcessAll() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(solvedField.getValue()).thenReturn(3);
        when(solvedField2.getValue()).thenReturn(5);
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(3)));
        when(solvedField2.showCandidates()).thenReturn(new ArrayList<>(List.of(5)));
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 5)));

        // Simulieren des Grids.
        when(mockGrid.getField(0, 0)).thenReturn(solvedField);
        when(mockGrid.getField(0, 1)).thenReturn(solvedField2);
        when(mockGrid.getField(0, 2)).thenReturn(emptyField1);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{solvedField, solvedField2, emptyField1});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen Simulieren.
        when(emptyField1.removeCandidate(3)).thenReturn(true);
        when(emptyField1.removeCandidate(5)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Regel muss drei und fünf aus Field1 entfernen.
        verify(emptyField1).removeCandidate(3);
        verify(emptyField1).removeCandidate(5);

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }
}
