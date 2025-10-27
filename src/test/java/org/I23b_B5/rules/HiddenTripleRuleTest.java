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
public class HiddenTripleRuleTest {

    @Mock
    private Grid mockGrid;

    @Mock
    private Field field1, field2, field3, field4, field5;

    @InjectMocks
    HiddenTripleRule rule;

    // Test für den positiven Fall: Drei Felder haben mehrere Kandidaten, ein Kandidat kann
    // aber nirgendwo anders in der Zeile, der Spalte oder dem Block sein.
    @Test
    void apply_WhenHiddenTripleExist_ShouldRemoveOthers() {
        //ARRANGE
        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field5.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4, 8))); // Enthält das triple 1, 4, 8.
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8, 9))); // Enthält das triple 1, 4, 8.
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8))); // Enthält nur das triple 1, 4, 8.
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5))); // Enthält nicht das triple 1, 4, 8.
        when(field5.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7))); // Enthält ebenfalls nicht das triple 1, 4, 8.
        // Verhalten des Grids simulieren.
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4, field5});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        when(mockGrid.getNineBox(0)).thenReturn(new Field[]{});

        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(2)).thenReturn(true);
        when(field2.removeCandidate(9)).thenReturn(true);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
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

        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    // Test für negativen Fall: Es gibt kein HiddenTriple. Regel darf nichts tun.
    @Test
    void apply_WhenNoHiddenTripleExist_ShouldDoNothing() {
        //ARRANGE
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4))); // Enthält 1 und 4.
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 3, 8))); // Enthält 1 und 8.
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(4, 5, 8))); // Enthält 4 und 8.
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 6))); // Enthält 1

        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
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
        verify(field4, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Wenn kein HiddenTriple existiert, darf es keine Änderungen geben.");
    }

    // Test für den Grenzfall: Ein Hidden Triple wird gefunden, aber die Zielfelder
    // enthalten bereits nur die Kandidaten des Paares.
    // Die Regel darf nichts tun.
    @Test
    void apply_WhenHiddenTripleFoundButFieldsAlreadyClean_ShouldDoNothing() {
        //ARRANGE
        // Field1, Field2 und Field3 bilden ein Hidden Triple haben aber keine anderen Kandidaten.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1 ,4)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(4, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 8)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));

        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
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
        verify(field4, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Keine Änderung erwartet, da die Zielfelder keine anderen Kandidaten haben.");
    }

    // Test für Grenzfall: HiddenTriple ist gefunden, aber Wert ist im anderen Feld nicht mehr verfügbar.
    @Test
    void apply_WhenHiddenTripleFoundButFieldAlreadySolved_ShouldDoNothing() {
        //ARRANGE
        when(field1.getValue()).thenReturn(1);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field4.getValue()).thenReturn(0);
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(4, 8, 9)));
        when(field4.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 5)));

        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3, field4});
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
        verify(field4, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Keine Änderung erwartet, da das Zielfeld bereits gelöst ist.");
    }
}
