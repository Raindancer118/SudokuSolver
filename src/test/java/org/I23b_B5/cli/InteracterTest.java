package org.I23b_B5.cli;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.io.IO;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.RulesLawyer;
import org.I23b_B5.model.Stats;
import org.I23b_B5.model.GridStatus; // Importieren
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.ArgumentCaptor;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.nio.file.Path; // Importieren
import java.nio.file.Paths; // Importieren
import java.util.List; // Importieren
import java.util.Arrays; // Importieren

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class InteracterTest {

    @Mock private Formatter formatterMock;
    @Mock private Stats statsMock;
    @Mock private IO ioMock;
    @Mock private RulesLawyer rulesLawyerMock;
    @Mock private Grid gridMock1;
    @Mock private Grid gridMock2;

    private ByteArrayOutputStream outputStream;
    private PrintStream consoleOut;
    private Interacter interacter;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        outputStream = new ByteArrayOutputStream();
        consoleOut = new PrintStream(outputStream);

        interacter = new Interacter(formatterMock, statsMock, ioMock, rulesLawyerMock, new ByteArrayInputStream("".getBytes()), consoleOut);
    }

    @Test
    public void testPrintStatsOutput() {
        String expectedSummary =
                "3 Sudokus\n"
                        + "1 gelöst\n"
                        + "1 nicht gelöst\n"
                        + "1 fehlerhaft\n"
                        + "500 Regelanwendungen";
        when(statsMock.formatSummary()).thenReturn(expectedSummary);

        interacter.printStats();
        verify(statsMock, times(1)).formatSummary();
        String actualOutput = outputStream.toString().trim();
        assertEquals(expectedSummary, actualOutput, "Die Ausgabe sollte exakt der formatierten Statistik entsprechen.");
    }
    @Test
    public void testHandleCommand_Solve_OrchestratesProcess() {
        // --- 1. Arrange (Vorbereitung) ---
        final String inputPathStr = "sudoku.in";
        final String outputPathStr = "output.out";
        final String puzzleLine1 = "0001Data1...";
        final String fileContent = puzzleLine1;

        // Schritt 1 & 2: Mocke io.readFile
        when(ioMock.readFile(any(Path.class))).thenReturn(fileContent);
        // (Annahme: new Grid() funktioniert)
        // --- 2. Act (Ausführung) ---
        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);

        // --- 3. Assert (Überprüfung) ---

        // 1. Datei gelesen?
        verify(ioMock, times(1)).readFile(any(Path.class));

        // 3b. Gelöst? (Prüfen, ob solve mit dem Grid UND den Stats aufgerufen wurde)
        verify(rulesLawyerMock, times(1)).solve(any(Grid.class), eq(statsMock));

        // 3c. Regeln gezählt?
        // (Wird NICHT mehr im InteracterTest geprüft! Das ist jetzt
        // ein interner Test für den RulesLawyerTest)
        verify(statsMock, never()).addRuleCount(anyInt());

        // 3e. Sudokus in Stats gespeichert?
        verify(statsMock, times(1)).addSudoku(anyString());

        // 4. Finale Datei geschrieben?
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }
    @Test
    public void testHandleCommand_Stats_CallsPrintStats() {
        when(statsMock.formatSummary()).thenReturn("Test Summary");
        interacter.handleCommand("stats");
        // Da handleCommand -> printStats() aufruft, wird geprüfen, ob der Interacter korrekt an printStats() delegiert hat.
        // Da wir printStats() im vorherigen Test als funktionierend verifiziert haben, prüfen wir hier nur, ob die Methode von printStats() aufgerufen wurde.
        verify(statsMock, times(1)).formatSummary();
    }

    @Test
    public void testHandleCommand_Stats() {
        when(statsMock.formatSummary()).thenReturn("Test Summary");
        interacter.handleCommand("stats");
        // Testet, ob die Delegation an statsMock.formatSummary() auslöst wurde.
        verify(statsMock, times(1)).formatSummary();
        // Keine weiteren Aufrufe notwendig, da der Output in testPrintStatsOutput geprüft wird.
    }

    @Test
    public void testHandleCommand_Exit() {
        interacter.handleCommand("exit");
        // Da wir das private 'running'-Flag nicht direkt prüfen können (Test First),
        // Wir prüfen, dass der Interacter keine weiteren Aktionen ausführt.
        verifyNoMoreInteractions(formatterMock);
        verifyNoMoreInteractions(statsMock);
        // Bei der Implementierung in Interacter.java muss 'handleCommand("exit") das private 'running = false' setzen, um diesen Test sinnvoll zu machen.
    }
}
