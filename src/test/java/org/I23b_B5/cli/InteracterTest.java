package org.I23b_B5.cli;
import org.I23b_B5.io.Formatter;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class InteracterTest {
    @Mock
    private Formatter formatterMock;
    @Mock
    private Stats statsMock;

    private ByteArrayOutputStream outputStream;
    private PrintStream consoleOut;
    private Interacter interacter;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        outputStream = new ByteArrayOutputStream();
        consoleOut = new PrintStream(outputStream);
        interacter = new Interacter(formatterMock, statsMock, new ByteArrayInputStream("".getBytes()), consoleOut);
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
    public void testHandleCommand_Stats_CallsPrintStats() {
        when(statsMock.formatSummary()).thenReturn("Test Summary");
        interacter.handleCommand("stats");
        // Da handleCommand -> printStats() aufruft, wird geprüfen, ob der Interacter korrekt an printStats() delegiert hat.
        // Da wir printStats() im vorherigen Test als funktionierend verifiziert haben, prüfen wir hier nur, ob die *abhängige* Methode von printStats() aufgerufen wurde.
        verify(statsMock, times(1)).formatSummary();
    }
    @Test
    public void testProcessSolveCommand() {
        final String inputPath = "path / to / input.in";
        final String outputPath = "path / to / output.out";
        final int RulesApplied = 123;
        // Der Formatter muss die Anzahl der angewandten Regeln zurückgeben.
        when(formatterMock.solvePuzzlesFromFile(inputPath, outputPath)).thenReturn(rulesApplied);
        interacter.processSolveCommand(inputPath, outputPath);
        // Prüfen, ob Interacter den Formatter mit den korrekten Pfaden aufgerufen hat.
        verify(formatterMock, times(1)).solvePuzzlesFromFile(inputPath, outputPath);
        // Prüfen, ob Interacter die zurückgegebene Regelanzahl an Stats übergeben hat.
        verify(statsMock, times(1)).addRuleCount(rulesApplied);
        // Sicherstellen, dass keine anderen, unerwarteten Aufrufe passiert sind
        verifyNoMoreInteractions(formatterMock);
        verifyNoMoreInteractions(statsMock);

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
    public void testHandleCommand_Solve() {
        final String inputPath = "sudoku.in";
        final String outputPath = "output.out";
        final int rulesApplied = 50;
        when(formatterMock.solvePuzzlesFromFile(anyString(), anyString())).thenReturn(rulesApplied);
        interacter.handleCommand("solve " + inputPath + " " + outputPath);
        // Testet, ob die Delegation an den Formatter auslöst wurde.
        verify(formatterMock, times(1)).solvePuzzlesFromFile(inputPath, outputPath);
        // Testet, ob handleCommand die Rückgabe an Stats weiterleitet hat (indirekt über processSolveCommand)
        verify(statsMock, times(1)).addRuleCount(rulesApplied);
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
