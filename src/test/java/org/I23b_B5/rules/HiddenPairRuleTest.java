package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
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

@ExtendWith(MockitoExtension.class)
public class HiddenPairRuleTest {

    @Mock
    private Grid mockGrid;

    @Mock
    private Field field1, field2, field3, field4;

    @InjectMocks
    HiddenPairRule rule;

    // Test für den positiven Fall: Zwei Felder haben mehrere Kandidaten, ein Kandidat kann
    // aber nirgendwo anders in der Zeile, der Spalte oder dem Block sein.
    @Test
    void apply_WhenHiddenPairExist_ShouldRemoveOthers() {
        //ARRANGE
        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 7, 9))); //Enthält das paar 2 und 9.
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 5, 9))); //Enthält nur das paar 2 und 9.
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 3, 8))); // Enthält nicht 2 und 9.
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 6))); //Enthält ebenfalls nicht 2 und 9.

        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(1)).thenReturn(true);
        when(field1.removeCandidate(7)).thenReturn(true);
        when(field2.removeCandidate(5)).thenReturn(true);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        // Regel muss 1 und 7 aus Field1 entfernt haben, 2 und 9 nicht.
        verify(field1).removeCandidate(1);
        verify(field1).removeCandidate(7);
        verify(field1, never()).removeCandidate(9);
        verify(field1, never()).removeCandidate(2);
        // Regel muss aus Field2 nur 5 entfernt haben.
        verify(field2).removeCandidate(5);
        verify(field2, never()).removeCandidate(9);
        verify(field2, never()).removeCandidate(2);
        // Regel darf aus Field3 und Field4 nichts entfernt haben.
        verify(field3, never()).removeCandidate(anyInt());
        verify(field4, never()).removeCandidate(anyInt());

        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    // Test für negativen Fall: Es gibt kein HiddenPair. Regel darf nichts verändern.
    @Test
    void apply_WhenNoHiddenPairExist_ShouldDoNothing() {
        //ARRANGE
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        // Jeder Kandidat kommt mindestens zweimal vor.
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 7, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 7, 6)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6)));

        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});


        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Wenn kein HiddenSingle existieren, darf es keine Änderungen geben.");
    }

    // Test für den Grenzfall: Ein Hidden Pair wird gefunden, aber die Zielfelder
    // enthalten bereits NUR die Kandidaten des Paares.
    // Die Regel darf nichts tun.
    @Test
    void apply_WhenHiddenPairFoundButFieldsAlreadyClean_ShouldDoNothing() {
        //ARRANGE
        // Field 1 und 2 bilden ein Hidden Pair haben aber keine anderen Kandidaten.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3 ,9)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 9)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4)));

        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Keine Änderung erwartet, da die Zielfelder keine anderen Kandidaten haben.");
    }

    // Test für Grenzfall: HiddenPair ist gefunden, aber Wert ist im anderen Feld nicht mehr verfügbar.
    @Test
    void apply_WhenHiddenPairFoundButFieldAlreadySolved_ShouldDoNothing() {
        //ARRANGE
        when(field1.getValue()).thenReturn(3);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 7)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 3, 4)));

        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());
        verify(field3, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Keine Änderung erwartet, da das Zielfeld bereits gelöst ist.");
    }
}
