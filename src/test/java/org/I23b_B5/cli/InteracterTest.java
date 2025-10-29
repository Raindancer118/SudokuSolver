package org.I23b_B5.cli;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.RulesLawyer;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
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


    private ByteArrayOutputStream outputStream;
    private PrintStream consoleOut;
    private Interacter interacter;
    private ArrayList<IRule> realRulesList;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        outputStream = new ByteArrayOutputStream();
        consoleOut = new PrintStream(outputStream);

        realRulesList = new ArrayList<>();
        lenient().when(gridMock1.getNineBox(anyInt())).thenReturn(new Field[0]);
        lenient().when(gridMock2.getNineBox(anyInt())).thenReturn(new Field[0]);
        lenient().when(gridMock1.getRow(anyInt())).thenReturn(new Field[0]);
        lenient().when(gridMock1.getColumn(anyInt())).thenReturn(new Field[0]);
        lenient().when(gridMock1.getNineBox(anyInt())).thenReturn(new Field[0]);

        lenient().when(gridMock2.getRow(anyInt())).thenReturn(new Field[0]);
        lenient().when(gridMock2.getColumn(anyInt())).thenReturn(new Field[0]);
        lenient().when(gridMock2.getNineBox(anyInt())).thenReturn(new Field[0]);
        interacter = new Interacter(formatterMock, statsMock, rulesLawyerMock, realRulesList, new ByteArrayInputStream("".getBytes()), consoleOut);
    }

    @Test
    public void testStartInteractiveLoop() {
        String inputCommands =
                "stats\n" +
                        "solve a.in b.out\n" +
                        "exit\n";

        ByteArrayInputStream inputStream = new ByteArrayInputStream(inputCommands.getBytes());
        // --- KORREKTUR ---
        // Übergib die ECHTE Liste
        interacter = new Interacter(formatterMock, statsMock, rulesLawyerMock, realRulesList, inputStream, consoleOut);

        // Mocke das Verhalten für alle erwarteten Aufrufe
        when(statsMock.formatSummary()).thenReturn("Statistik-Zusammenfassung");
        List<Grid> gridList = List.of(gridMock1);
        when(formatterMock.getInput(Paths.get("a.in"))).thenReturn(gridList); // Annahme: Formatter gibt List<Grid> zurück

        interacter.startInteractiveLoop();

        // Verifizierungen
        verify(statsMock, times(1)).formatSummary();
        verify(formatterMock, times(1)).getInput(Paths.get("a.in"));

        verify(statsMock, times(1)).saveSudoku(anyString()); // Wird vom echten RulesLawyer gerufen
        verify(formatterMock, times(1)).writeOutput("b.out", statsMock);
    }

    @Test
    public void testHandleCommand_Solve_OrchestratesProcess() {
        final String inputPathStr = "sudoku.in";
        final String outputPathStr = "output.out";
        List<Grid> returnedGrids = List.of(gridMock1, gridMock2); // Zwei Grids
        when(formatterMock.getInput(any(Path.class))).thenReturn(returnedGrids); // Annahme: Formatter gibt List<Grid> zurück

        // --- GELÖSCHT ---
        // when(rulesLawyerMock.getRules()).thenReturn(rulesListMock); // Nicht mehr nötig

        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);

        // Input gerufen?
        verify(formatterMock, times(1)).getInput(any(Path.class));

        // Wurden die Ergebnisse gespeichert (von den echten RulesLawyern)?
        verify(statsMock, times(2)).saveSudoku(anyString());
        verify(statsMock, times(2)).recordStatus(anyString());

        // Output gerufen?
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
        // when(rulesLawyerMock.getRules()).thenReturn(rulesListMock); // Nicht nötig
        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);
        verify(formatterMock, times(1)).getInput(any(Path.class));

        // Da die Schleife leer ist, wird nie ein RulesLawyer erstellt oder solve gerufen.

        verify(statsMock, never()).saveSudoku(anyString());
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
