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
 * Diese Testklasse prüft die Implementierung der Hidden Triple Sudoku-Regel gemäß der Sudoku Strategie Hidden Triple.
 * Genutzt wird die Teststruktur Arrange-Act-Assert.
 * Jeder Test prüft genau einen Sachverhalt. Die Klasse folgt der Single Responsibility für Tests.
 * Gemäß der Vorgaben werden Mocks verwendet, um das Verhalten zu simulieren.
 */

@ExtendWith(MockitoExtension.class)
public class HiddenTripleRuleTest {

    // Mock des Grids.
    @Mock
    private Grid mockGrid;

    // Mock der Felder.
    @Mock
    private Field field1, field2, field3, field4, field5;

    // Mock des Stats
    @Mock
    private Stats mockStats;

    // Zu testende Klasse.
    @InjectMocks
    HiddenTripleRule rule;

    /* Test für den positiven Fall: Drei Felder haben mehrere Kandidaten, ein Kandidat kann
     * aber nirgendwo anders in der Zeile sein.
     */
    @Test
    void apply_WhenHiddenTripleExistInRow_ShouldRemoveOthers() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field5.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4, 8)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8, 9)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));
        when(field5.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4, field5});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(2)).thenReturn(true);
        when(field2.removeCandidate(9)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Regel muss 2 und 9 aus Field1 entfernt haben.
        verify(field1).removeCandidate(2);
        verify(field1, never()).removeCandidate(1);
        verify(field1, never()).removeCandidate(4);
        verify(field1, never()).removeCandidate(8);

        // Regel muss aus Field2 nur 9 entfernt haben.
        verify(field2).removeCandidate(9);
        verify(field2, never()).removeCandidate(1);
        verify(field2, never()).removeCandidate(4);
        verify(field2, never()).removeCandidate(8);

        // Regel darf aus Field3, Field4 und Field5 nichts entfernt haben.
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4, never()).removeCandidate(anyInt());
        verify(field5, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Drei Felder haben mehrere Kandidaten, ein Kandidat kann
     * aber nirgendwo anders in der Spalte sein.
     */
    @Test
    void apply_WhenHiddenTripleExistInColumn_ShouldRemoveOthers() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field5.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4, 8)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8, 9)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));
        when(field5.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{field1, field2, field3, field4, field5});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(2)).thenReturn(true);
        when(field2.removeCandidate(9)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Regel muss 2 und 9 aus Field1 entfernt haben.
        verify(field1).removeCandidate(2);
        verify(field1, never()).removeCandidate(1);
        verify(field1, never()).removeCandidate(4);
        verify(field1, never()).removeCandidate(8);

        // Regel muss aus Field2 nur 9 entfernt haben.
        verify(field2).removeCandidate(9);
        verify(field2, never()).removeCandidate(1);
        verify(field2, never()).removeCandidate(4);
        verify(field2, never()).removeCandidate(8);

        // Regel darf aus Field3, Field4 und Field5 nichts entfernt haben.
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4, never()).removeCandidate(anyInt());
        verify(field5, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Drei Felder haben mehrere Kandidaten, ein Kandidat kann
     * aber nirgendwo anders in der Spalte sein.
     */
    @Test
    void apply_WhenHiddenTripleExistInBox_ShouldRemoveOthers() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field5.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4, 8)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8, 9)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));
        when(field5.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2, field3, field4, field5});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(2)).thenReturn(true);
        when(field2.removeCandidate(9)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Regel muss 2 und 9 aus Field1 entfernt haben.
        verify(field1).removeCandidate(2);
        verify(field1, never()).removeCandidate(1);
        verify(field1, never()).removeCandidate(4);
        verify(field1, never()).removeCandidate(8);

        // Regel muss aus Field2 nur 9 entfernt haben.
        verify(field2).removeCandidate(9);
        verify(field2, never()).removeCandidate(1);
        verify(field2, never()).removeCandidate(4);
        verify(field2, never()).removeCandidate(8);

        // Regel darf aus Field3, Field4 und Field5 nichts entfernt haben.
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4, never()).removeCandidate(anyInt());
        verify(field5, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    // Test für negativen Fall: Es gibt kein HiddenTriple. Regel darf nichts tun.
    @Test
    void apply_WhenNoHiddenTripleExist_ShouldDoNothing() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 3, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(4, 5, 8)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 6)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // ACT

        //Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Kein Feld darf verändert worden sein.
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Wenn kein HiddenTriple existiert, darf es keine Änderungen geben.");
    }

    /* Test für den Grenzfall: Ein Hidden Triple wird gefunden, aber die Zielfelder
     * enthalten bereits nur die Kandidaten des Paares.
     * Die Regel darf nichts tun.
     */
    @Test
    void apply_WhenHiddenTripleFoundButFieldsAlreadyClean_ShouldDoNothing() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1 ,4)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(4, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 8)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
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
        verify(field4, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung erwartet, da die Zielfelder keine anderen Kandidaten haben.");
    }

    // Test für Grenzfall: HiddenTriple ist gefunden, aber Wert ist im anderen Feld nicht mehr verfügbar.
    @Test
    void apply_WhenHiddenTripleFoundButFieldAlreadySolved_ShouldDoNothing() {
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(1);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(4, 8, 9)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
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
        verify(field4, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung erwartet, da das Zielfeld bereits gelöst ist.");
    }
}
