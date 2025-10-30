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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/*
 * Diese Testklasse prüft die Implementierung der Naked Triple Sudoku-Regel gemäß der Sudoku Strategie Naked Triple.
 * Genutzt wird die Teststruktur Arrange-Act-Assert.
 * Jeder Test prüft genau einen Sachverhalt. Die Klasse folgt der Single Responsibility für Tests.
 * Gemäß der Vorgaben werden Mocks verwendet, um das Verhalten zu simulieren.
 */

@ExtendWith(MockitoExtension.class)
public class NakedTripleRuleTest {

    // Mock des Grids
    @Mock
    private Grid mockGrid;

    // Mock der Felder.
    @Mock
    private Field field1, field2, field3, otherField1, otherField2;

    // Mock des Stats
    @Mock
    private Stats mockStats;

    // Zu testende Klasse.
    @InjectMocks
    private NakedTripleRule rule;

    /* Test für den positiven Fall: Drei Felder bilden ein Naked Triple in der Zeile {1, 5, 8}.
     * Andere Felder enthalten einzelte Kandidaten des Triples.
     * Die Regel entfernt die Triple-Kandidaten korrekt aus anderen Feldern der Gruppe.
     */
    @Test
    void apply_WhenNakedTripleExistsInRow_ShouldRemoveCandidatesFromOtherFields() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(otherField2.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 8)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3, 4)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, otherField1, otherField2});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(otherField1.removeCandidate(1)).thenReturn(true);
        when(otherField2.removeCandidate(1)).thenReturn(false);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(otherField2.removeCandidate(8)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Die Triple-Kandidaten müssen bei otherField1 und 2 entfernt worden sein.
        verify(otherField1).removeCandidate(1);
        verify(otherField2).removeCandidate(5);
        verify(otherField2).removeCandidate(8);

        // Die Felder des Triples selbst dürfen nicht verändert werden.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Drei Felder bilden ein Naked Triple in der Spalte {1, 5, 8}.
     * Andere Felder enthalten einzelte Kandidaten des Triples.
     * Die Regel entfernt die Triple-Kandidaten korrekt aus anderen Feldern der Gruppe.
     */
    @Test
    void apply_WhenNakedTripleExistsInCol_ShouldRemoveCandidatesFromOtherFields() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(otherField2.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 8)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3, 4)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{field1, field2, field3, otherField1, otherField2});
        when(mockGrid.getColumn(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(otherField1.removeCandidate(1)).thenReturn(true);
        when(otherField2.removeCandidate(1)).thenReturn(false);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(otherField2.removeCandidate(8)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Die Triple-Kandidaten müssen bei otherField1 und 2 entfernt worden sein.
        verify(otherField1).removeCandidate(1);
        verify(otherField2).removeCandidate(5);
        verify(otherField2).removeCandidate(8);

        // Die Felder des Triples selbst dürfen nicht verändert werden.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Drei Felder bilden ein Naked Triple in der Box {1, 5, 8}.
     * Andere Felder enthalten einzelte Kandidaten des Triples.
     * Die Regel entfernt die Triple-Kandidaten korrekt aus anderen Feldern der Gruppe.
     */
    @Test
    void apply_WhenNakedTripleExistsInBox_ShouldRemoveCandidatesFromOtherFields() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(otherField2.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 8)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3, 4)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7, 8)));

        // Verhalten des Grids simulieren.
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.calculateBox(0, 3)).thenReturn(1);
        when(mockGrid.calculateBox(0, 6)).thenReturn(2);
        when(mockGrid.calculateBox(3, 0)).thenReturn(3);
        when(mockGrid.calculateBox(3, 3)).thenReturn(4);
        when(mockGrid.calculateBox(3, 6)).thenReturn(5);
        when(mockGrid.calculateBox(6, 0)).thenReturn(6);
        when(mockGrid.calculateBox(6, 3)).thenReturn(7);
        when(mockGrid.calculateBox(6, 6)).thenReturn(8);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2, field3, otherField1, otherField2});
        when(mockGrid.getNineBox(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(otherField1.removeCandidate(1)).thenReturn(true);
        when(otherField2.removeCandidate(1)).thenReturn(false);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(otherField2.removeCandidate(8)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Die Triple-Kandidaten müssen bei otherField1 und 2 entfernt worden sein
        verify(otherField1).removeCandidate(1);
        verify(otherField2).removeCandidate(5);
        verify(otherField2).removeCandidate(8);

        // Die Felder des Triples selbst dürfen nicht verändert werden.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den negativen Fall: Es gibt kein Naked Triple.
     * Die Regel darf aus Feldern und anderen Feldern nicht entfernen.
     */
    @Test
    void apply_WhenNoNakedTripleExists_ShouldDoNothing() {
        // ARRANGE

        // Fields Simulieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(otherField2.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 4, 5)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(6 ,7)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(7, 8, 9)));

        // Grid Simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, otherField1, otherField2});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Kein Feld darf verändert worden sein.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());
        verify(otherField2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine änderungen erwartet");
    }

    /* Test für den negativen Fall: Es gibt Felder mit 2 oder 3 Kandidaten, aber ihre
     * Vereinigungsmenge enthält mehr als 3 verschiedene Kandidaten.
     * Die Regel darf nichts tun.
     */
    @Test
    void apply_WhenUnionOfCandidatesIsGreaterThanThree_ShouldDoNothing() {
        // ARRANGE

        // Fields Simulieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6)));

        // Grid Simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, otherField1});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Kein Feld darf verändert worden sein.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung erwartet, wenn die Vereinigung größer als 3 ist.");
    }

    /* Test für den Grenzfall: Ein Triple {1, 5, 8} wird gefunden, aber die Kandidaten sind
     * bei den anderen Feldern bereits entfernt. Die Regel darf nichts tun.
     */
    @Test
    void apply_WhenTripleExistsButCandidatesAlreadyRemoved_ShouldReportZeroChanges() {
        // ARRANGE

        // Fields Simulieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 8)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 4)));

        // Grid Simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, otherField1});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Simulieren removeCandidate "false".
        when(otherField1.removeCandidate(1)).thenReturn(false);
        when(otherField1.removeCandidate(5)).thenReturn(false);
        when(otherField1.removeCandidate(8)).thenReturn(false);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Die Triple-Kandidaten müssen bei otherField1 und 2 versucht worden sein zu entfernen.
        verify(otherField1).removeCandidate(1);
        verify(otherField1).removeCandidate(5);
        verify(otherField1).removeCandidate(8);

        // Die Felder des Triples selbst dürfen nicht verändert werden.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung darf gemeldet werden, wenn Kandidaten schon entfernt waren.");
    }

     /* Test für Grenzfall: Prüft, ob gelöste Felder bei der
      * Suche nach potenziellen Naked Triples korrekt ignoriert werden.
      */
    @Test
    void apply_WhenPotentialTripleIncludesSolvedField_ShouldIgnoreSolvedField() {
        // ARRANGE

        // Fields Simulieren.
        when(field1.getValue()).thenReturn(9);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(otherField1.getValue()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 5)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 8)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 5, 8)));

        // Grid Simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, otherField1});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Es darf kein Kandidat gelöscht worden sein.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderungen sollten gemacht werden, da gelöste Felder bei der Triple-Erkennung ignoriert werden müssen.");
    }
}

