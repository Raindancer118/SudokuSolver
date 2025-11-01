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

    // Ein Puffer, um die Konsolenausgabe (out.println) abzufangen, anstatt sie auf die echte Konsole zu schreiben.
    // Das ermöglicht das Testen von Ausgaben wie Fehlermeldungen oder Statistiken.
    private ByteArrayOutputStream outputStream;
    private PrintStream consoleOut;
    private Interacter interacter;
    private ArrayList<IRule> realRulesList;

    @BeforeEach
    public void setUp() {
        // Initialisiert alle mit @Mock markierten Felder.
        MockitoAnnotations.openMocks(this);
        outputStream = new ByteArrayOutputStream();
        consoleOut = new PrintStream(outputStream);

        realRulesList = new ArrayList<>();
        // Konfiguriert das Standardverhalten der Grid-Mocks.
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

    // Prüft den gesamten interaktiven Ablauf mit mehreren Befehlen.
    // Simuliert die Eingabe der Befehle stats, solve a.in b.out und exit mithilfe eines ByteArrayInputStream.
    // Mockt das erwartete Verhalten.
    // Interacter.startInteractiveLoop(); führt die simulierte Schleife aus.
    // Verifizierung (verify): Prüft, ob formatSummary(), getInput(), writeOutput() genau einmal aufgerufen wurden.
    @Test
    public void testStartInteractiveLoop() {
        String inputCommands =
                "stats\n" +
                        "solve a.in b.out\n" +
                        "exit\n";

        ByteArrayInputStream inputStream = new ByteArrayInputStream(inputCommands.getBytes());
        // Übergib die Liste
        interacter = new Interacter(formatterMock, statsMock, rulesLawyerMock, realRulesList, inputStream, consoleOut);

        // Mocke das Verhalten für alle erwarteten Aufrufe
        when(statsMock.formatSummary()).thenReturn("Statistik-Zusammenfassung");
        List<Grid> gridList = List.of(gridMock1);
        when(formatterMock.getInput(Paths.get("a.in"), statsMock)).thenReturn(gridList); // Annahme: Formatter gibt List<Grid> zurück

        interacter.startInteractiveLoop();
        // Verifizierungen
        verify(statsMock, times(1)).formatSummary();
        verify(formatterMock, times(1)).getInput(Paths.get("a.in"), statsMock);

        verify(statsMock, times(1)).saveSudoku(anyString()); // Wird vom echten RulesLawyer gerufen
        verify(formatterMock, times(1)).writeOutput("b.out", statsMock);
    }

    // Testet den kritischen solve-Ablauf: Input lesen, Grids lösen, Output schreiben.
    // Simuliert, dass der Formatter eine Liste mit zwei Grids (gridMock1, gridMock2) zurückgibt.
    @Test
    public void testHandleCommand_Solve_OrchestratesProcess() {
        final String inputPathStr = "sudoku.in";
        final String outputPathStr = "output.out";
        List<Grid> returnedGrids = List.of(gridMock1, gridMock2); // Zwei Grids
        when(formatterMock.getInput(any(Path.class), eq(statsMock))).thenReturn(returnedGrids);

        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);
        // Input gerufen?
        verify(formatterMock, times(1)).getInput(any(Path.class), eq(statsMock));
        // Wurden die Ergebnisse gespeichert (von den echten RulesLawyern)?
        verify(statsMock, times(2)).saveSudoku(anyString());
        verify(statsMock, times(2)).recordStatus(anyString());
        // Output gerufen?
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }

    // Stellt sicher, dass der stats-Befehl funktioniert und die Ausgabe korrekt auf der Konsole landet.
    //
    @Test
    public void testPrintStatsOutput() {
        String expectedSummary = "Statistik-Text";
        when(statsMock.formatSummary()).thenReturn(expectedSummary);

        interacter.printStats();
        // Prüft mit verify, ob die Methode aufgerufen wurde.
        verify(statsMock, times(1)).formatSummary();
        // Prüft mit assertEquals, ob der abgefangene Konsolen-Output den erwarteten Statistik-Text enthält.
        assertEquals(expectedSummary.trim(), outputStream.toString().trim());
    }

    // Testet den Fall, dass die Eingabedatei Sudokus enthält.
    // Prüft, dass nie statsMock.saveSudoku(...) aufgerufen wird (da keine Grids zum Lösen vorhanden waren),
    // aber formatterMock.writeOutput(...) dennoch einmal am Ende aufgerufen wird.
    @Test
    public void testHandleCommand_Solve_EmptyFile() {
        final String inputPathStr = "empty.in";
        final String outputPathStr = "output.out";
        when(formatterMock.getInput(any(Path.class), eq(statsMock))).thenReturn(new ArrayList<Grid>());
        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);
        verify(formatterMock, times(1)).getInput(any(Path.class), eq(statsMock));
        // Da die Schleife leer ist, wird nie ein RulesLawyer erstellt oder solve gerufen.

        verify(statsMock, never()).saveSudoku(anyString());
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }

    // Testet das Fehlverhalten, wenn der solve-Befehl falsch eingegeben wird (zwei Argumente fehlen).
    @Test
    public void testHandleCommand_Solve_InvalidArguments() {
        interacter.handleCommand("solve onlyOneArgument");
        // Wir prüfen nur, dass KEINE Aktionen ausgelöst wurden.
        verifyNoMoreInteractions(statsMock, formatterMock, rulesLawyerMock);
    }

    // Testet, wie der Interacter auf unbekannte Befehle reagiert.
    // Stellt sicher, dass keine anderen Interaktionen ausgelöst wurden
    @Test
    public void testHandleCommand_UnknownCommand() {
        interacter.handleCommand("blablabla");
        // Wir prüfen nur, dass keine Aktionen (solve, write) ausgelöst wurden.
        // rulesLawyerMock wird bei ungültigen Argumenten nie involviert.
        verifyNoMoreInteractions(statsMock, formatterMock, rulesLawyerMock);
    }

    // Führt den Befehl stats auf dem Interacter aus, was intern die Methode printStats() aufruft
    //
    @Test
    public void testHandleCommand_Stats() {
        when(statsMock.formatSummary()).thenReturn("Test Summary");
        interacter.handleCommand("stats");
        // Prüft, ob der Interacter die Methode formatSummary() des statsMock genau einmal aufgerufen hat
        verify(statsMock, times(1)).formatSummary();
        // Prüft, ob der zurückgegebene Text auch tatsächlich auf dem simulierten Konsolen-Output ausgegeben wurde.
        assertTrue(outputStream.toString().contains("Test Summary"));
    }

    // Stellt sicher, dass der exit-Befehl nur das interne running-Flag ändert, ohne andere Komponenten aufzurufen.
    @Test
    public void testHandleCommand_Exit() {
        interacter.handleCommand("exit");
        // stellt sicher, dass keine unnötigen Aufrufe an Formatter oder Stats gesendet werden
        verifyNoMoreInteractions(formatterMock, statsMock);
    }
}
