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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClaimingTripleRuleTest {
    //simuliertes Sudoku-Gitter-Objekt
    @Mock
    private Grid mockGrid;

    // Erstelle mehrere simulierte Sudoku-Feld-Objekte.
    // Mehr Felder für das Triple-Szenario
    @Mock
    private Field fieldR0C0, fieldR0C1, fieldR0C2, fieldR1C0, fieldR1C1, fieldR2C0;

    // Mocken der Stats
    @Mock
    private Stats mockStats;

    //Erstelle die tatsächliche zu testende Klasse und injiziert alle Mock-Objekte
    @InjectMocks
    ClaimingTripleRule rule;

    //Hilfsmethode zur Erstellung einer Liste von Kandidaten
    private List<Integer> candidates(Integer... nums) {
        return new ArrayList<>(Arrays.asList(nums));
    }

    //wird vor jedem einzelnen Test ausgeführt, um eine einheitliche Ausgangssituation zu schaffen
    @BeforeEach
    void setupCommonMocks() {
        // Grundlegende Mocks
        lenient().when(mockGrid.calculateBox(0, 0)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(0, 1)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(0, 2)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(1, 0)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(1, 1)).thenReturn(0);
        lenient().when(mockGrid.calculateBox(2, 0)).thenReturn(0);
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
     * Testet den Claiming-Triple-Fall in einer ZEILE.
     * Alle Kandidaten für '5' in Zeile 0 liegen in drei Feldern in Box 0.
     * '5' sollte aus anderen Feldern in Box 0 entfernt werden.
     */
    @Test
    public void apply_WhenClaimingTripleExistsInRow_ShouldRemoveOthersInBox(){
        // Zeile 0 hat Kandidat '5' nur in (0,0), (0,1), (0,2) -> alle (genau 3) in Box 0
        // Feld (1,1) ist AUCH in Box 0, hat Kandidat '5', liegt aber NICHT in Zeile 0 -> hier wird entfernt

        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 5)); // Hat 5

        lenient().when(fieldR0C1.getValue()).thenReturn(0);
        lenient().when(fieldR0C1.getRow()).thenReturn(0);
        lenient().when(fieldR0C1.getColumn()).thenReturn(1);
        lenient().when(fieldR0C1.showCandidates()).thenReturn(candidates(2, 5)); // Hat 5

        lenient().when(fieldR0C2.getValue()).thenReturn(0);
        lenient().when(fieldR0C2.getRow()).thenReturn(0);
        lenient().when(fieldR0C2.getColumn()).thenReturn(2);
        lenient().when(fieldR0C2.showCandidates()).thenReturn(candidates(3, 5)); // Hat 5

        // Feld in Box 0, aber nicht Zeile 0
        lenient().when(fieldR1C1.getValue()).thenReturn(0);
        lenient().when(fieldR1C1.getRow()).thenReturn(1);
        lenient().when(fieldR1C1.getColumn()).thenReturn(1);
        lenient().when(fieldR1C1.showCandidates()).thenReturn(candidates(4, 5, 9)); // Hat 5
        lenient().when(fieldR1C1.removeCandidate(5)).thenReturn(true);

        // GRID MOCKS:
        // Zeile 0 enthält genau die drei Felder mit Kandidat 5
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1, fieldR0C2});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{fieldR1C1}); // Feld zum Entfernen

        // Box 0 enthält alle relevanten Felder
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1, fieldR0C2, fieldR1C1});

        // Spalten
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{fieldR0C0});
        lenient().when(mockGrid.getColumn(1)).thenReturn(new Field[]{fieldR0C1, fieldR1C1});
        lenient().when(mockGrid.getColumn(2)).thenReturn(new Field[]{fieldR0C2});

        int changes = rule.apply(mockGrid, mockStats);


        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR0C1, never()).removeCandidate(anyInt());
        verify(fieldR0C2, never()).removeCandidate(anyInt());
        verify(fieldR1C1).removeCandidate(5); // Hier muss entfernt werden

        assertEquals(1, changes);
    }

    /**
     * Testet den Claiming-Triple-Fall in einer Spalte.
     * Alle Kandidaten für '5' in Spalte 0 liegen in drei Feldern in Box 0.
     * '5' sollte aus anderen Feldern in Box 0 entfernt werden.
     */
    @Test
    public void apply_WhenClaimingTripleExistsInColumn_ShouldRemoveOthersInBox(){
        // Spalte 0 hat Kandidat '5' nur in (0,0), (1,0), (2,0) -> alle (genau 3) in Box 0
        // Feld (1,1) ist AUCH in Box 0, hat Kandidat '5', liegt aber NICHT in Spalte 0 -> hier wird entfernt

        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 5));

        lenient().when(fieldR1C0.getValue()).thenReturn(0);
        lenient().when(fieldR1C0.getRow()).thenReturn(1);
        lenient().when(fieldR1C0.getColumn()).thenReturn(0);
        lenient().when(fieldR1C0.showCandidates()).thenReturn(candidates(2, 5));

        lenient().when(fieldR2C0.getValue()).thenReturn(0);
        lenient().when(fieldR2C0.getRow()).thenReturn(2);
        lenient().when(fieldR2C0.getColumn()).thenReturn(0);
        lenient().when(fieldR2C0.showCandidates()).thenReturn(candidates(3, 5));

        // Feld in Box 0, aber nicht Spalte 0
        lenient().when(fieldR1C1.getValue()).thenReturn(0);
        lenient().when(fieldR1C1.getRow()).thenReturn(1);
        lenient().when(fieldR1C1.getColumn()).thenReturn(1);
        lenient().when(fieldR1C1.showCandidates()).thenReturn(candidates(4, 5, 9));
        lenient().when(fieldR1C1.removeCandidate(5)).thenReturn(true);


        // Spalte 0 enthält genau die drei Felder
        lenient().when(mockGrid.getColumn(0)).thenReturn(new Field[]{fieldR0C0, fieldR1C0, fieldR2C0});
        lenient().when(mockGrid.getColumn(1)).thenReturn(new Field[]{fieldR1C1});

        // Box 0 enthält alle relevanten Felder
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{fieldR0C0, fieldR1C0, fieldR2C0, fieldR1C1});

        // Zeilen
        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{fieldR1C0, fieldR1C1});
        lenient().when(mockGrid.getRow(2)).thenReturn(new Field[]{fieldR2C0});

        int changes = rule.apply(mockGrid, mockStats);

        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR1C0, never()).removeCandidate(anyInt());
        verify(fieldR2C0, never()).removeCandidate(anyInt());
        verify(fieldR1C1).removeCandidate(5);

        assertEquals(1, changes);
    }

    /**
     * Testet den Fall, dass keine Claiming-Situation vorliegt (nur 2 Kandidaten).
     */
    @Test
    public void apply_WhenOnlyClaimingPairExists_ShouldDoNothing(){
        // Zeile 0 hat Kandidat '5' nur in (0,0), (0,1) -> beide in Box 0 (ist ein paar)

        lenient().when(fieldR0C0.getValue()).thenReturn(0);
        lenient().when(fieldR0C0.getRow()).thenReturn(0);
        lenient().when(fieldR0C0.getColumn()).thenReturn(0);
        lenient().when(fieldR0C0.showCandidates()).thenReturn(candidates(1, 5));

        lenient().when(fieldR0C1.getValue()).thenReturn(0);
        lenient().when(fieldR0C1.getRow()).thenReturn(0);
        lenient().when(fieldR0C1.getColumn()).thenReturn(1);
        lenient().when(fieldR0C1.showCandidates()).thenReturn(candidates(2, 5));

        // Feld in Box 0, aber nicht Zeile 0
        lenient().when(fieldR1C1.getValue()).thenReturn(0);
        lenient().when(fieldR1C1.getRow()).thenReturn(1);
        lenient().when(fieldR1C1.getColumn()).thenReturn(1);
        lenient().when(fieldR1C1.showCandidates()).thenReturn(candidates(4, 5, 9));

        lenient().when(mockGrid.getRow(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1});
        lenient().when(mockGrid.getRow(1)).thenReturn(new Field[]{fieldR1C1});
        lenient().when(mockGrid.getNineBox(0)).thenReturn(new Field[]{fieldR0C0, fieldR0C1, fieldR1C1});

        int changes = rule.apply(mockGrid, mockStats);

        // VERIFY: Nichts darf entfernt werden, da es kein Triple ist
        verify(fieldR0C0, never()).removeCandidate(anyInt());
        verify(fieldR0C1, never()).removeCandidate(anyInt());
        verify(fieldR1C1, never()).removeCandidate(anyInt());

        assertEquals(0, changes);
    }
}
