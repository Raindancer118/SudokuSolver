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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HiddenSingleRuleTest {

    @Mock
    private Grid mockGrid;

    @Mock
    private Field field1, field2, field3;

    @InjectMocks
    HiddenSingleRule rule;


    // Test für den positiven Fall: Ein Feld hat mehrere Kandidaten, ein Kandidat kann
    // aber nirgendwo anders in der Zeile, der Spalte oder dem Block sein.
    @Test
    void apply_WhenHiddenSingleExist_ShouldRemoveOthers(){
        //ARRANGE
        // Verhalten der Fields definieren.
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 5)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 8)));
        // Verhalten des Grid simulieren.
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2, field3});
        // Erfolgreiches entfernen simulieren.
        when(field1.removeCandidate(1)).thenReturn(true);
        when(field1.removeCandidate(2)).thenReturn(true);
        when(field2.removeCandidate(anyInt())).thenReturn(false);
        when(field3.removeCandidate(anyInt())).thenReturn(false);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        // Das Entfernen von 1 und 2 muss erfolgreich gewesen sein.
        verify(field1).removeCandidate(1);
        verify(field1).removeCandidate(2);
        // 5 darf nicht entfernt worden sein.
        verify(field1, never()).removeCandidate(5);
        // Aus den anderen Feldern darf keine Zahl entfernt worden sein.
        verify(field2, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());

        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    // Test für negativen Fall: Es gibt kein HiddenSingle
    // alle Kandidaten kommen nicht oder mehrfach vor.
    @Test
    void apply_WhenNoHiddenSingleExist_ShouldDoNothing(){
        //ARRANGE
        when(field1.getValue()).thenReturn(0);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        // Jeder Kandidat kommt mindestens zweimal vor.
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 4)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 4)));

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

    // Test für Grenzfall: HiddenSingle ist gefunden, aber Wert ist im anderen Feld nicht mehr verfügbar.
    @Test
    void apply_WhenHiddenSingleFoundButFieldAlreadySolved_ShouldDoNothing(){
        //ARRANGE
        when(field1.getValue()).thenReturn(3);
        when(field2.getValue()).thenReturn(0);
        when(field3.getValue()).thenReturn(0);
        when(field1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3)));
        when(field2.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(field3.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));


        when(mockGrid.getRow(0)).thenReturn(new Field[]{field1, field2});
        when(mockGrid.getRow(not(eq(0)))).thenReturn(new Field[]{});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});


        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(field1, never()).removeCandidate(anyInt());
        verify(field2, never()).removeCandidate(anyInt());

        assertEquals(0, changes, "Keine Änderung erwartet sofern das Zielfeld bereits gelöst ist.");
    }
}
