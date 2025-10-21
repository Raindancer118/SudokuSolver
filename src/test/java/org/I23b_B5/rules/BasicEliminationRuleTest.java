package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BasicEliminationRuleTest {

    // Simulieren des Grids
    @Mock
    private Grid mockGrid;

    // Simulieren der Felder
    @Mock
    private Field solvedField, solvedField2, emptyField1, emptyField2;

    // Zu testende Klasse
    @InjectMocks
    private BasicEliminationRule rule;

    // Test für den positiven Fall: Ein gelöstes Feld existiert und die Regel
    // entfernt dessen Wert erfolgreich als Kandidat bei den Nachbarfeldern.
    @Test
    void apply_WhenSolvedFieldExists_ShouldRemoveCandidateFromPeers() {
        //ARRANGE
        // Definieren des gelösten Feldes und der Kandidatenliste
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(3)));
        when(solvedField.getValue()).thenReturn(3);

        // Definieren der leeren Felder wo der Kandidat entfernt werden soll.
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 7)));
        when(emptyField2.showCandidates()).thenReturn(new ArrayList<>(List.of(3, 5, 8)));

        // Simulieren des Grid-Verhaltens.
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(mock(Field.class));
        when(mockGrid.getField(3, 3)).thenReturn(solvedField);
        when(mockGrid.getField(3, 4)).thenReturn(emptyField1);
        when(mockGrid.getField(4, 3)).thenReturn(emptyField2);

        when(mockGrid.getRow(3)).thenReturn(new Field[]{solvedField, emptyField1});
        when(mockGrid.getColumn(3)).thenReturn(new Field[]{solvedField, emptyField2});
        when(mockGrid.calculateBox(3, 3)).thenReturn(4);
        when(mockGrid.getNineBox(4)).thenReturn(new Field[]{solvedField, emptyField1, emptyField2});

        // Simulieren, dass das Entfernen der Kandidaten erfolgreich ist.
        when(emptyField1.removeCandidate(3)).thenReturn(true, false);
        when(emptyField2.removeCandidate(3)).thenReturn(true, false);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        // Prüfen, ob die Methode exakt so oft wie erwartet aufgerufen wurde.
        verify(emptyField1, atLeastOnce()).removeCandidate(3); //Prüft, ob in Feld 1 die 3 entfernt wurde.
        verify(emptyField2, atLeastOnce()).removeCandidate(3); //Prüft, ob in Feld 2 die 3 entfernt wurde.
        assertEquals(2, changes, "Die Regel muss die Summe aller erfolgreichen Änderungen melden.");
    }

    // Test des negativen Falls: Es gibt keine gelösten Felder.
    // Die Regel muss das erkennen und darf nichts tun.
    @Test
    void apply_WhenNoSolvedFieldsExist_ShouldDoNothing() {
        //ARRANGE: Sorge dafür, dass jedes Feld, das vom Grid zurückgegeben wird, ungelöst ist.
        Field unSolvedField = mock(Field.class);
        when(unSolvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 2)));
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(unSolvedField);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(unSolvedField, never()).removeCandidate(anyInt());
        assertEquals(0, changes, "Wenn keine gelösten Felder existieren, darf es keine Änderungen geben.");
    }

    // Ein Kandidat soll entfernt werden, ist aber
    // im Nachbarfeld gar nicht mehr vorhanden.
    @Test
    void apply_WhenCandidateAlreadyRemoved_ShouldReportZeroChanges() {
        //ARRANGE
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(7)));
        when(solvedField.getValue()).thenReturn(7);
        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 6))); //Enthält nicht die sieben.

        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(mock(Field.class));
        when(mockGrid.getField(0, 0)).thenReturn(solvedField);
        when(mockGrid.getField(0, 1)).thenReturn(emptyField1);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{solvedField, emptyField1});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Simulieren, dass removeCandidate "false" zurückgibt.
        when(emptyField1.removeCandidate(7)).thenReturn(false);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(emptyField1).removeCandidate(7);
        assertEquals(0, changes, "Die Anzahl muss null sein");
    }

    // Mehrere Felder in einer Gruppe sind gelöst und beide Werte müssen entfernt werden.
    @Test
    void apply_WhenMultipleSolvedFieldsInGroup_ShouldProcessAll() {
        //ARRANGE
        when(solvedField.showCandidates()).thenReturn(new ArrayList<>(List.of(3)));
        when(solvedField.getValue()).thenReturn(3);

        when(solvedField2.showCandidates()).thenReturn(new ArrayList<>(List.of(5)));
        when(solvedField2.getValue()).thenReturn(5);

        when(emptyField1.showCandidates()).thenReturn(new ArrayList<>(List.of(1, 3, 5)));

        // Simulieren des Grids.
        when(mockGrid.getField(anyInt(), anyInt())).thenReturn(mock(Field.class));
        when(mockGrid.getField(0, 0)).thenReturn(solvedField);
        when(mockGrid.getField(0, 1)).thenReturn(solvedField2);
        when(mockGrid.getField(0, 2)).thenReturn(emptyField1);
        when(mockGrid.getRow(0)).thenReturn(new Field[]{solvedField, solvedField2, emptyField1});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});
        // Erfolgreiches entfernen Simulieren.
        when(emptyField1.removeCandidate(3)).thenReturn(true);
        when(emptyField1.removeCandidate(5)).thenReturn(true);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(emptyField1).removeCandidate(3);
        verify(emptyField1).removeCandidate(5);
        assertEquals(2, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }
}
