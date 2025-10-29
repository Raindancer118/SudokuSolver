package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.rules.ClaimingPairRule;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class ClaimingPairRuleTest {

    @Mock
    private Grid mockGrid;

    @Mock
    private Field fieldR0C0, fieldR0C1, fieldR1C0, fieldR1C1, fieldR3C0;


    @InjectMocks
    ClaimingPairRule rule;


    private List<Integer> candidates(Integer... nums) {
        return new ArrayList<>(Arrays.asList(nums));
    }

    @BeforeEach
    void setupCommonMocks() {
        // Grundlegende Mocks, die oft benötigt werden
        lenient().when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(0, 1)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(1, 0)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(1, 1)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(3, 0)).thenReturn(3);
        // Sorge dafür, dass alle Zeilen, Spalten und Boxen
        // standardmäßig ein leeres Array zurückgeben.
        for (int i = 0; i < 9; i++) {
            lenient().when(mockGrid.getRow(i)).thenReturn(new Field[0]);
            lenient().when(mockGrid.getColumn(i)).thenReturn(new Field[0]);
            lenient().when(mockGrid.getNineBox(i)).thenReturn(new Field[0]);
        }
    }


    /**
     * Testet den Claiming-Pair-Fall in einer ZEILE.
     * Alle Kandidaten für '4' in Zeile 0 liegen in ZWEI Feldern in Box 0.
     * '4' sollte aus anderen Feldern in Box 0 entfernt werden.
     */
    @Test
    public void apply_WhenClaimingPairExistsInRow_ShouldRemoveOthersInBox(){
        // Zeile 0 hat Kandidat '4' nur in (0,0) und (0,1) -> beide (genau 2) in Box 0
        // Feld (1,0) ist AUCH in Box 0, hat Kandidat '4', liegt aber NICHT in Zeile 0 -> hier wird entfernt

        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 4, 7)); // Hat 4

        lenient().when(fieldR0C1.getValue()).thenReturn(0);
        lenient().when(fieldR0C1.getRow()).thenReturn(0);
        lenient().when(fieldR0C1.getColumn()).thenReturn(1);
        lenient().when(fieldR0C1.showCandidates()).thenReturn(candidates(2, 4, 8)); // Hat 4

        // Feld in Box 0, aber nicht Zeile 0
        lenient().when(fieldR1C0.getValue()).thenReturn(0);
        lenient().when(fieldR1C0.getRow()).thenReturn(1);
        lenient().when(fieldR1C0.getColumn()).thenReturn(0);
        lenient().when(fieldR1C0.showCandidates()).thenReturn(candidates(3, 4, 9)); // Hat 4
        lenient().when(fieldR1C0.removeCandidate(4)).thenReturn(true);

        // GRID MOCKS:
        // Zeile 0 enthält genau die beiden Felder mit Kandidat 4
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{fieldR1C0});

        // Box 0 enthält die relevanten Felder
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1, fieldR1C0});

        // Spalten
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{fieldR0C0, fieldR1C0});
        lenient().when(mockGrid.getColumn(1)).thenReturn(new Field[]{fieldR0C1});

        // TEST DURCHFÜHREN
        int changes = rule.apply(mockGrid);

        // VERIFIZIERUNG:
        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR0C1, never()).removeCandidate(anyInt());
        verify(fieldR1C0).removeCandidate(4);

        assertEquals(1, changes);
    }


    /**
     * Testet den Claiming-Pair-Fall in einer SPALTE.
     * Alle Kandidaten für '4' in Spalte 0 liegen in ZWEI Feldern in Box 0.
     * '4' sollte aus anderen Feldern in Box 0 entfernt werden.
     */
    @Test
    public void apply_WhenClaimingPairExistsInColumn_ShouldRemoveOthersInBox(){
        // Spalte 0 hat Kandidat '4' nur in (0,0) und (1,0) -> beide (genau 2) in Box 0
        // Feld (0,1) ist AUCH in Box 0, hat Kandidat '4', liegt aber NICHT in Spalte 0 -> hier wird entfernt

        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 4, 7)); // Hat 4

        lenient().when(fieldR1C0.getValue()).thenReturn(0);
        lenient().when(fieldR1C0.getRow()).thenReturn(1);
        lenient().when(fieldR1C0.getColumn()).thenReturn(0);
        lenient().when(fieldR1C0.showCandidates()).thenReturn(candidates(2, 4, 8)); // Hat 4

        // Feld in Box 0, aber nicht Spalte 0
        lenient().when(fieldR0C1.getValue()).thenReturn(0);
        lenient().when(fieldR0C1.getRow()).thenReturn(0);
        lenient().when(fieldR0C1.getColumn()).thenReturn(1);
        lenient().when(fieldR0C1.showCandidates()).thenReturn(candidates(3, 4, 9)); // Hat 4
        lenient().when(fieldR0C1.removeCandidate(4)).thenReturn(true);

        // GRID MOCKS:
        // Spalte 0 enthält genau die beiden Felder mit Kandidat 4
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{fieldR0C0, fieldR1C0});
        lenient().when(mockGrid.getColumn(1)).thenReturn(new Field[]{fieldR0C1});

        // Box 0 enthält die relevanten Felder
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{fieldR0C0, fieldR1C0, fieldR0C1});

        // Zeilen
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{fieldR1C0});

        // TEST DURCHFÜHREN
        int changes = rule.apply(mockGrid);

        // VERIFIZIERUNG:
        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR1C0, never()).removeCandidate(anyInt());
        verify(fieldR0C1).removeCandidate(4);

        assertEquals(1, changes);
    }


    /**
     * Testet den Fall, dass keine Claiming-Situation vorliegt (Kandidaten in versch. Boxen).
     */
    @Test
    public void apply_WhenNoClaimingSituationExists_ShouldDoNothing() {
        // Zeile 0 hat Kandidat '4' in (0,0) [Box 0] und (0,3) [Box 1]

        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 4, 7)); // Hat 4

        Field fieldR0C3 = mock(Field.class); // Neues Feld
        lenient().when(fieldR0C3.getValue()).thenReturn(0);
        lenient().when(fieldR0C3.getRow()).thenReturn(0);
        lenient().when(fieldR0C3.getColumn()).thenReturn(3);
        lenient().when(fieldR0C3.showCandidates()).thenReturn(candidates(4, 5, 6)); // Hat 4
        lenient().when(mockGrid.calculateBox(0, 3)).thenReturn(1);

        // GRID MOCKS:
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C3});

        // TEST DURCHFÜHREN
        int changes = rule.apply(mockGrid);

        // VERIFIZIERUNG:
        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR0C3, never()).removeCandidate(anyInt());

        assertEquals(0, changes);
    }
}
