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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.AdditionalMatchers.not;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/*
 * Diese Testklasse prüft die Implementierung der Twin Pair Sudoku-Regel gemäß der Sudoku Strategie Naked Pair.
 * Genutzt wird die Teststruktur Arrange-Act-Assert.
 * Jeder Test prüft genau einen Sachverhalt. Die Klasse folgt der Single Responsibility für Tests.
 * Gemäß der Vorgaben werden Mocks verwendet, um das Verhalten zu simulieren.
 */

@ExtendWith(MockitoExtension.class)
public class TwinPairRuleTest {

    // Mock des Grids
    @Mock
    private Grid mockGrid;

    // Mock der Felder
    @Mock
    private Field pairField1, pairField2, otherField1, otherField2, irrelevantField;

    // Mock der Stats
    @Mock
    private Stats mockStats;

    // Zu testende Klasse
    @InjectMocks
    private TwinPairRule rule;

    /* Test für den positiven Fall: Zwei Felder bilden ein Twin Pair,
     * und die Regel entfernt die Kandidaten des Paares korrekt aus anderen Feldern der Zeile.
     */
    @Test
    void apply_WhenTwinPairExists_ShouldRemoveCandidatesFromOtherFieldsInRow() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5, 8)));
        when(irrelevantField.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 9)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1, otherField2, irrelevantField});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(otherField1.removeCandidate(3)).thenReturn(true);
        when(otherField1.removeCandidate(5)).thenReturn(false);
        when(otherField2.removeCandidate(3)).thenReturn(true);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(irrelevantField.removeCandidate(3)).thenReturn(false);
        when(irrelevantField.removeCandidate(5)).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Aus otherField1 muss drei und fünf entfernt worden sein.
        verify(otherField1).removeCandidate(3);
        verify(otherField1).removeCandidate(5);

        // Aus otherField2 muss drei und fünf entfernt worden sein.
        verify(otherField2).removeCandidate(3);
        verify(otherField2).removeCandidate(5);

        // Aus irrelevantField muss drei und fünf probiert werden zu entfernen.
        verify(irrelevantField).removeCandidate(3);
        verify(irrelevantField).removeCandidate(5);

        // Die Felder des Paares selbst dürfen nicht verändert werden.
        verify(pairField1, never()).removeCandidate(anyInt());
        verify(pairField2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Zwei Felder bilden ein Twin Pair,
     * und die Regel entfernt die Kandidaten des Paares korrekt aus anderen Feldern der Spalte.
     */
    @Test
    void apply_WhenTwinPairExists_ShouldRemoveCandidatesFromOtherFieldsInColumn() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5, 8)));
        when(irrelevantField.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 9)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1, otherField2, irrelevantField});
        when(mockGrid.getColumn(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(otherField1.removeCandidate(3)).thenReturn(true);
        when(otherField1.removeCandidate(5)).thenReturn(false);
        when(otherField2.removeCandidate(3)).thenReturn(true);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(irrelevantField.removeCandidate(3)).thenReturn(false);
        when(irrelevantField.removeCandidate(5)).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Aus otherField1 muss drei und fünf entfernt worden sein.
        verify(otherField1).removeCandidate(3);
        verify(otherField1).removeCandidate(5);

        // Aus otherField2 muss drei und fünf entfernt worden sein.
        verify(otherField2).removeCandidate(3);
        verify(otherField2).removeCandidate(5);

        // Aus irrelevantField muss drei und fünf probiert werden zu entfernen.
        verify(irrelevantField).removeCandidate(3);
        verify(irrelevantField).removeCandidate(5);

        // Die Felder des Paares selbst dürfen nicht verändert werden.
        verify(pairField1, never()).removeCandidate(anyInt());
        verify(pairField2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Zwei Felder bilden ein Twin Pair,
     * und die Regel entfernt die Kandidaten des Paares korrekt aus anderen Feldern der Box.
     */
    @Test
    void apply_WhenTwinPairExists_ShouldRemoveCandidatesFromOtherFieldsInBox() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5, 8)));
        when(irrelevantField.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 9)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1, otherField2, irrelevantField});

        // Erfolgreiches entfernen simulieren.
        when(otherField1.removeCandidate(3)).thenReturn(true);
        when(otherField1.removeCandidate(5)).thenReturn(false);
        when(otherField2.removeCandidate(3)).thenReturn(true);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(irrelevantField.removeCandidate(3)).thenReturn(false);
        when(irrelevantField.removeCandidate(5)).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Aus otherField1 muss drei und fünf entfernt worden sein.
        verify(otherField1).removeCandidate(3);
        verify(otherField1).removeCandidate(5);

        // Aus otherField2 muss drei und fünf entfernt worden sein.
        verify(otherField2).removeCandidate(3);
        verify(otherField2).removeCandidate(5);

        // Aus irrelevantField muss drei und fünf probiert werden zu entfernen.
        verify(irrelevantField).removeCandidate(3);
        verify(irrelevantField).removeCandidate(5);

        // Die Felder des Paares selbst dürfen nicht verändert werden.
        verify(pairField1, never()).removeCandidate(anyInt());
        verify(pairField2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den negativen Fall: Es gibt keine Felder mit genau zwei Kandidaten.
     * Die Regel darf nichts tun.
     */
    @Test
    void apply_WhenNoFieldsWithTwoCandidates_ShouldDoNothing() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(irrelevantField.showCandidates()).thenReturn(new ArrayList<>(Set.of(1)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 4)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{irrelevantField, otherField1, otherField2});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Kein Feld darf verändert worden sein.
        verify(irrelevantField, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());
        verify(otherField2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung erwartet, wenn keine Felder mit genau zwei Kandidaten existieren.");
    }

    //Test für den negativen Fall: Es gibt Felder mit zwei Kandidaten, aber keine davon bilden ein Paar.
    @Test
    void apply_WhenTwoCandidateFieldsExistButNoPair_ShouldDoNothing() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 4)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3, 4, 5)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Kein Feld darf verändert worden sein.
        verify(pairField1, never()).removeCandidate(anyInt());
        verify(pairField2, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung erwartet, wenn keine Felder mit genau zwei gleichen Kandidaten existieren.");
    }

    /* Test für den Grenzfall: Ein Paar wird gefunden, aber die Kandidaten sind
     * bei den anderen Feldern bereits entfernt.
     */
    @Test
    void apply_WhenPairExistsButCandidatesAlreadyRemoved_ShouldReportZeroChanges() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8))); // anderes Feld hat die Kandidaten nicht.

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Simulieren removeCandidate "false".
        when(otherField1.removeCandidate(3)).thenReturn(false);
        when(otherField1.removeCandidate(5)).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Es darf kein Kandidat gelöscht worden sein.
        verify(otherField1).removeCandidate(3);
        verify(otherField1).removeCandidate(5);

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung darf gemeldet werden");
    }
}
