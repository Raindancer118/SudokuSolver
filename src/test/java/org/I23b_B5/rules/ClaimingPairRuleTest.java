package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClaimingPairRuleTest {
    //simuliertes Sudoku-Gitter-Objekt
    @Mock
    private Grid mockGrid;

    //Erstelle mehrere simulierte Sudoku-Feld-Objekte
    @Mock
    private Field fieldR0C0, fieldR0C1, fieldR1C2,
            fieldR3C3, fieldR4C3, fieldR3C4,
            fieldR3C0;

    // Mocken der Stats
    @Mock
    private Stats mockStats;

    //Erstelle die tatsächliche zu testende Klasse und injiziert alle Mock-Objekte
    @InjectMocks
    ClaimingPairRule rule;

    //Hilfsmethode zur Erstellung einer Liste von Kandidaten
    private List<Integer> candidates(Integer... nums) {
        return new ArrayList<>(Arrays.asList(nums));
    }
    //wird vor jedem einzelnen Test ausgeführt, um eine einheitliche Ausgangssituation zu schaffen
    @BeforeEach
    void setupCommonMocks() {
        //Setzt alle Mock-Objekte zurück, damit keine Konfigurationen oder Zählvorgänge aus vorherigen Tests den aktuellen Test beeinflussen
        reset(mockGrid, fieldR0C0, fieldR0C1, fieldR1C2,
                fieldR3C3, fieldR4C3, fieldR3C4, fieldR3C0);
        // Standardmäßig leere Arrays zurückgeben
        for (int i = 0; i < 9; i++) {
            lenient().when(mockGrid.getRow(i)).thenReturn(new Field[0]);
            lenient().when(mockGrid.getColumn(i)).thenReturn(new Field[0]);
            lenient().when(mockGrid.getNineBox(i)).thenReturn(new Field[0]);
        }

        // Mocks für calculateBox
        lenient().when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(0, 1)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(1, 2)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(3, 3)).thenReturn(4);
        lenient().when(mockGrid.calculateBox(4, 3)).thenReturn(4);
        lenient().when(mockGrid.calculateBox(3, 4)).thenReturn(4);
        lenient().when(mockGrid.calculateBox(3, 0)).thenReturn(3);
    }

    /**
     * Testet Claiming Pair in ZEILE 0.
     */
    @Test
    public void apply_WhenClaimingPairExistsInRow_ShouldRemoveOthersInBox(){
        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 4, 7));

        lenient().when(fieldR0C1.getValue()).thenReturn(0);
        lenient().when(fieldR0C1.getRow()).thenReturn(0);
        lenient().when(fieldR0C1.getColumn()).thenReturn(1);
        lenient().when(fieldR0C1.showCandidates()).thenReturn(candidates(2, 4, 8));

        lenient().when(fieldR1C2.getValue()).thenReturn(0);
        lenient().when(fieldR1C2.getRow()).thenReturn(1);
        lenient().when(fieldR1C2.getColumn()).thenReturn(2);
        lenient().when(fieldR1C2.showCandidates()).thenReturn(candidates(3, 4, 9));
        lenient().when(fieldR1C2.removeCandidate(4)).thenReturn(true);

        // GRID MOCKS (Überschreiben die Defaults):
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1});
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1, fieldR1C2});

        assertTrue(mockingDetails(fieldR0C1).isMock(), "fieldR0C1 must be a Mockito mock");
        System.out.println("DEBUG: fieldR0C1 coords = " + fieldR0C1.getRow() + "," + fieldR0C1.getColumn());
        System.out.println("DEBUG: claiming row = " + 0);
        // TEST
        int changes = rule.apply(mockGrid, mockStats);

        // VERIFY
        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR0C1, never()).removeCandidate(anyInt());
        verify(fieldR1C2).removeCandidate(4);
        assertEquals(1, changes);
    }


    /**
     * Testet Claiming Pair in SPALTE 3.
     */
    @Test
    public void apply_WhenClaimingPairExistsInColumn_ShouldRemoveOthersInBox(){
        // SETUP:
        lenient().when(fieldR3C3.getValue()).thenReturn(0);
        lenient().when(fieldR3C3.getRow()).thenReturn(3);
        lenient().when(fieldR3C3.getColumn()).thenReturn(3);
        lenient().when(fieldR3C3.showCandidates()).thenReturn(candidates(1, 5, 7));

        lenient().when(fieldR4C3.getValue()).thenReturn(0);
        lenient().when(fieldR4C3.getRow()).thenReturn(4);
        lenient().when(fieldR4C3.getColumn()).thenReturn(3);
        lenient().when(fieldR4C3.showCandidates()).thenReturn(candidates(2, 5, 8));

        lenient().when(fieldR3C4.getValue()).thenReturn(0);
        lenient().when(fieldR3C4.getRow()).thenReturn(3);
        lenient().when(fieldR3C4.getColumn()).thenReturn(4);
        lenient().when(fieldR3C4.showCandidates()).thenReturn(candidates(3, 5, 9));
        lenient().when(fieldR3C4.removeCandidate(5)).thenReturn(true);

        // GRID MOCKS (Überschreiben die Defaults):
        lenient().when(mockGrid.getColumn(3)).thenReturn(new Field[]{fieldR3C3, fieldR4C3});
        lenient().when(mockGrid.getNineBox(4)).thenReturn(new Field[]{fieldR3C3, fieldR4C3, fieldR3C4});

        // TEST
        int changes = rule.apply(mockGrid, mockStats);

        // VERIFY
        verify(fieldR3C3, never()).removeCandidate(anyInt());
        verify(fieldR4C3, never()).removeCandidate(anyInt());
        verify(fieldR3C4).removeCandidate(5);
        assertEquals(1, changes);
    }


    /**
     * Testet den Fall, dass keine Claiming-Situation vorliegt.
     */
    @Test
    public void apply_WhenNoClaimingSituationExists_ShouldDoNothing() {
        // Spalte 0 hat Kandidat '4' in (0,0) [Box 0] und (3,0) [Box 3]
        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 4, 7));

        // KORREKTUR: Dieses Feld (fieldR3C0) ist jetzt oben gemockt
        lenient().when(fieldR3C0.getValue()).thenReturn(0);
        lenient().when(fieldR3C0.getRow()).thenReturn(3);
        lenient().when(fieldR3C0.getColumn()).thenReturn(0);
        lenient().when(fieldR3C0.showCandidates()).thenReturn(candidates(4, 5, 6));

        // GRID MOCKS (Überschreiben die Defaults):
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{fieldR0C0, fieldR3C0});

        // TEST
        int changes = rule.apply(mockGrid, mockStats);

        // VERIFY
        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR3C0, never()).removeCandidate(anyInt());
        assertEquals(0, changes);
    }
}
