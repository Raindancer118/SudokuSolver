package org.I23b_B5.cli;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.RulesLawyer;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class InteracterTest {

    @Mock private Formatter formatterMock;
    @Mock private Stats statsMock;
    @Mock private RulesLawyer rulesLawyerMock;
    @Mock private Grid gridMock1;
    @Mock private Grid gridMock2;
    @Mock private ArrayList<IRule> rulesListMock;

    private ByteArrayOutputStream outputStream;
    private PrintStream consoleOut;
    private Interacter interacter;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        outputStream = new ByteArrayOutputStream();
        consoleOut = new PrintStream(outputStream);

        interacter = new Interacter(formatterMock, statsMock, rulesLawyerMock, rulesListMock, new ByteArrayInputStream("".getBytes()), consoleOut);
    }

    @Test
    public void testStartInteractiveLoop() {
        String inputCommands =
                "stats\n" +
                        "solve a.in b.out\n" +
                        "exit\n";

        ByteArrayInputStream inputStream = new ByteArrayInputStream(inputCommands.getBytes());
        interacter = new Interacter(formatterMock, statsMock, rulesLawyerMock, rulesListMock, inputStream, consoleOut);

        // Mocke das Verhalten für alle erwarteten Aufrufe
        when(statsMock.formatSummary()).thenReturn("Statistik-Zusammenfassung");
        List<Grid> gridList = List.of(gridMock1); // Ein Grid zum Testen der Schleife
        when(formatterMock.getInput(Paths.get("a.in"))).thenReturn(gridList);

        interacter.startInteractiveLoop();
        // Verifiziert, dass der 'stats'-Befehl funktioniert hat
        verify(statsMock, times(1)).formatSummary();
        // Verifiziert, dass der 'solve'-Befehl den Input gelesen hat
        verify(formatterMock, times(1)).getInput(Paths.get("a.in"));
        // Verifiziert, dass der 'solve'-Befehl den Output geschrieben hat
        verify(formatterMock, times(1)).writeOutput("b.out", statsMock);
    }

    @Test
    public void testHandleCommand_Solve_OrchestratesProcess() {
        final String inputPathStr = "sudoku.in";
        final String outputPathStr = "output.out";
        List<Grid> returnedGrids = List.of(gridMock1, gridMock2); // Zwei Grids
        when(formatterMock.getInput(any(Path.class))).thenReturn(returnedGrids);

        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);

        //Input gerufen?
        ArgumentCaptor<Path> pathCaptor = ArgumentCaptor.forClass(Path.class);
        verify(formatterMock, times(1)).getInput(pathCaptor.capture());
        assertEquals(inputPathStr, pathCaptor.getValue().toString());
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }

    @Test
    public void testPrintStatsOutput() {
        String expectedSummary = "Statistik-Text";
        when(statsMock.formatSummary()).thenReturn(expectedSummary);

        interacter.printStats();

        verify(statsMock, times(1)).formatSummary();
        assertEquals(expectedSummary.trim(), outputStream.toString().trim());
    }


    @Test
    public void testHandleCommand_Solve_EmptyFile() {
        final String inputPathStr = "empty.in";
        final String outputPathStr = "output.out";
        when(formatterMock.getInput(any(Path.class))).thenReturn(new ArrayList<Grid>());
        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);

        verify(formatterMock, times(1)).getInput(any(Path.class));
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }

    //Testet 'solve' mit ungültiger Anzahl von Argumenten.
    @Test
    public void testHandleCommand_Solve_InvalidArguments() {
        interacter.handleCommand("solve onlyOneArgument");
        assertTrue(outputStream.toString().contains("Fehler"));
        verifyNoMoreInteractions(statsMock, formatterMock);
    }

    //Testet einen unbekannten Befehl.
    @Test
    public void testHandleCommand_UnknownCommand() {
        interacter.handleCommand("blablabla");
        assertTrue(outputStream.toString().contains("Unbekannter Befehl"));
        // KORREKTUR: rulesLawyerMock aus NoMoreInteractions entfernt.
        verifyNoMoreInteractions(statsMock, formatterMock);
    }

    @Test
    public void testHandleCommand_Stats() {
        when(statsMock.formatSummary()).thenReturn("Test Summary");
        interacter.handleCommand("stats");
        verify(statsMock, times(1)).formatSummary();
        assertTrue(outputStream.toString().contains("Test Summary"));
    }

    @Test
    public void testHandleCommand_Exit() {
        interacter.handleCommand("exit");
        // KORREKTUR: rulesLawyerMock aus NoMoreInteractions entfernt.
        verifyNoMoreInteractions(formatterMock, statsMock);
    }
}
