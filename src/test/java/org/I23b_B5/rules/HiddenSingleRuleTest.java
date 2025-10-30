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
 * Diese Testklasse prüft die Implementierung der Hidden Single Sudoku-Regel gemäß der Sudoku Strategie Hidden Single.
 * Genutzt wird die Teststruktur Arrange-Act-Assert.
 * Jeder Test prüft genau einen Sachverhalt. Die Klasse folgt der Single Responsibility für Tests.
 * Gemäß der Vorgaben werden Mocks verwendet, um das Verhalten zu simulieren.
 */

@ExtendWith(MockitoExtension.class)
public class HiddenSingleRuleTest {

    // Mock des Grids.
    @Mock
    private Grid mockGrid;

    // Mock der Felder.
    @Mock
    private Field field1, field2, field3;

    // Mock des Zählobjekts.
    @Mock
    private Stats mockStats;

    // Zu testende Klasse.
    @InjectMocks
    HiddenSingleRule rule;


    /* Test für den positiven Fall: Ein Feld hat mehrere Kandidaten, ein Kandidat kann
     * aber nirgendwo anders in der Zeile sein.
     */
    @Test
    void apply_WhenHiddenSingleExistInRow_ShouldRemoveOthers(){
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 8)));

        // Verhalten des Grid simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(1)).thenReturn(true);
        when(field1.removeCandidate(2)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Das Entfernen von eins und zwei aus field1 muss erfolgreich gewesen sein.
        verify(field1).removeCandidate(1);
        verify(field1).removeCandidate(2);

        // Fünf darf nicht entfernt worden sein aus field1.
        verify(field1, never()).removeCandidate(5);

        // Aus den anderen Feldern darf keine Zahl entfernt worden sein.
        verify(field2, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Ein Feld hat mehrere Kandidaten, ein Kandidat kann
     * aber nirgendwo anders in der Spalte sein.
     */
    @Test
    void apply_WhenHiddenSingleExistInColumn_ShouldRemoveOthers(){
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 8)));

        // Verhalten des Grid simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(0)).thenReturn(new Field[]{field1, field2, field3});
        when(mockGrid.getColumn(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(1)).thenReturn(true);
        when(field1.removeCandidate(2)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Das Entfernen von eins und zwei aus field1 muss erfolgreich gewesen sein.
        verify(field1).removeCandidate(1);
        verify(field1).removeCandidate(2);

        // Fünf darf nicht entfernt worden sein aus field1.
        verify(field1, never()).removeCandidate(5);

        // Aus den anderen Feldern darf keine Zahl entfernt worden sein.
        verify(field2, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für den positiven Fall: Ein Feld hat mehrere Kandidaten, ein Kandidat kann
     * aber nirgendwo anders in der Box sein.
     */
    @Test
    void apply_WhenHiddenSingleExistInBox_ShouldRemoveOthers(){
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 8)));

        // Verhalten des Grid simulieren.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(1);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{field1, field2, field3});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(1)).thenReturn(true);
        when(field1.removeCandidate(2)).thenReturn(true);

        // ACT

        // Test auf Regel anwenden.
        int changes = rule.apply(mockGrid, mockStats);

        // ASSERT

        // Das Entfernen von eins und zwei aus field1 muss erfolgreich gewesen sein.
        verify(field1).removeCandidate(1);
        verify(field1).removeCandidate(2);

        // Fünf darf nicht entfernt worden sein aus field1.
        verify(field1, never()).removeCandidate(5);

        // Aus den anderen Feldern darf keine Zahl entfernt worden sein.
        verify(field2, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    /* Test für negativen Fall: Es gibt kein HiddenSingle
     * alle Kandidaten kommen nicht oder mehrfach vor.
     */
    @Test
    void apply_WhenNoHiddenSingleExist_ShouldDoNothing(){
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 4)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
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

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Wenn kein HiddenSingle existieren, darf es keine Änderungen geben.");
    }

    // Test für Grenzfall: HiddenSingle ist gefunden, aber Wert ist im anderen Feld nicht mehr verfügbar.
    @Test
    void apply_WhenHiddenSingleFoundButFieldAlreadySolved_ShouldDoNothing(){
        // ARRANGE

        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(3);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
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

        // Prüfung auf korrekte Anzahl der Änderungen.
        assertEquals(0, changes, "Keine Änderung erwartet sofern das Zielfeld bereits gelöst ist.");
    }
}
