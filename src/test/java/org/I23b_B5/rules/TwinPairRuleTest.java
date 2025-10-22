package org.I23b_B5.rules;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class TwinPairRuleTest {

    @Mock
    private Grid mockGrid;

    // Simulieren der Felder
    @Mock
    private Field pairField1, pairField2, otherField1, otherField2, irrelevantField;

    // Zu testende Klasse
    @InjectMocks
    private TwinPairRule rule;

    // Diese Methode wird vor jedem Test ausgeführt
    @BeforeEach
    void setUp() {
        // Standardverhalten: Leere Gruppen zurückgeben, um NullPointerExceptions zu vermeiden.
        // Die Regel iteriert über alle Zeilen, Spalten und Boxen, also müssen wir ein Standardverhalten festlegen.
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[0]);
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[0]);
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[0]);
        // Die Regel ruft auch calculateBox auf, also brauchen wir auch hierfür ein Standardverhalten.
        when(mockGrid.calculateBox(anyInt(), anyInt())).thenReturn(0);
    }

    // Test für den positiven Fall: Zwei Felder bilden ein "Twin Pair",
    // und die Regel entfernt die Kandidaten des Paares korrekt aus anderen Feldern der Gruppe.
    @Test
    void apply_WhenTwinPairExists_ShouldRemoveCandidatesFromOtherFields() {
        //ARRANGE
        // Definieren der Felder die das paar Bilden.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));

        // Definieren der sonstigen Felder der Gruppe.
        // Enthält einen der Kandidaten.
        when(otherField1.showCandidates()).thenReturn(new ArrayList<> (Set.of(1, 3, 6)));
        //Enthält beide Kandidaten.
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5, 8)));
        // Enthält keinen der Kandidaten.
        when(irrelevantField.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 9)));

        // Grid Verhalten Simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1, otherField2, irrelevantField});
        // Für Spalten und Blöcke wird nichts gefunden.
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        // Simulieren des erfolgreichen entfernens.
        when(otherField1.removeCandidate(3)).thenReturn(true);
        when(otherField1.removeCandidate(5)).thenReturn(false);
        when(otherField2.removeCandidate(3)).thenReturn(true);
        when(otherField2.removeCandidate(5)).thenReturn(true);
        when(irrelevantField.removeCandidate(3)).thenReturn(false);
        when(irrelevantField.removeCandidate(5)).thenReturn(false);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(otherField1).removeCandidate(3);
        verify(otherField1).removeCandidate(5);
        verify(otherField2).removeCandidate(3);
        verify(otherField2).removeCandidate(5);
        verify(irrelevantField).removeCandidate(3);
        verify(irrelevantField).removeCandidate(5);
        verify(pairField1, never()).removeCandidate(anyInt());
        verify(pairField2, never()).removeCandidate(anyInt());

        assertEquals(3, changes, "Die Regel muss die korrekte Anzahl aller erfolgreichen Änderungen melden.");
    }

    // Test für den negativen Fall: Es gibt keine Felder mit genau zwei Kandidaten.
    // Die Regel darf nichts tun.
    @Test
    void apply_WhenNoFieldsWithTwoCandidates_ShouldDoNothing() {
        //ARRANGE
        // Definieren der Felder mit einem oder 3+ Kandidaten
        when(irrelevantField.showCandidates()).thenReturn(new ArrayList<>(Set.of(1)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(2, 3, 4)));
        when(otherField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(5, 6, 7, 8)));

        // Grid Simulieren
        when(mockGrid.getRow(anyInt())).thenReturn(new Field[]{irrelevantField, otherField1, otherField2});
        when(mockGrid.getColumn(anyInt())).thenReturn(new Field[]{});
        when(mockGrid.getNineBox(anyInt())).thenReturn(new Field[]{});

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(irrelevantField, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());
        verify(otherField2, never()).removeCandidate(anyInt());
        assertEquals(0, changes, "Keine Änderung erwartet, wenn keine Felder mit genau zwei Kandidaten existieren.");
    }

    //Test für den negativen Fall: Es gibt Felder mit zwei Kandidaten, aber keine davon bilden ein Paar.
    @Test
    void apply_WhenTwoCandidateFieldsExistButNoPair_ShouldDoNothing() {
        //ARRANGE
        // Definieren der Felder mit zwei Kandidaten die unterschiedlich sind.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 4)));
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 2, 3, 4, 5)));

        // Grid Simulieren
        when(mockGrid.getRow(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1});

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(pairField1, never()).removeCandidate(anyInt());
        verify(pairField2, never()).removeCandidate(anyInt());
        verify(otherField1, never()).removeCandidate(anyInt());
        assertEquals(0, changes, "Keine Änderung erwartet, wenn keine Felder mit genau zwei gleichen Kandidaten existieren.");
    }

    // Test für den Grenzfall: Ein Paar wird gefunden, aber die Kandidaten sind
    // bei den anderen Feldern bereits entfernt.
    @Test
    void apply_WhenPairExistsButCandidatesAlreadyRemoved_ShouldReportZeroChanges() {
        // ARRANGE
        // Definieren des paares.
        when(pairField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        when(pairField2.showCandidates()).thenReturn(new ArrayList<>(Set.of(3, 5)));
        // anderes Feld hat die Kandidaten nicht.
        when(otherField1.showCandidates()).thenReturn(new ArrayList<>(Set.of(1, 4, 8)));

        // Grid Verhalten Simulieren.
        when(mockGrid.getRow(0)).thenReturn(new Field[]{pairField1, pairField2, otherField1});

        // Simulieren removeCandidate "false".
        when(otherField1.removeCandidate(3)).thenReturn(false);
        when(otherField1.removeCandidate(5)).thenReturn(false);

        //ACT
        int changes = rule.apply(mockGrid);

        //ASSERT
        verify(otherField1).removeCandidate(3);
        verify(otherField1).removeCandidate(5);
        assertEquals(0, changes, "Keine änderung darf gemeldet werden");
    }
}
