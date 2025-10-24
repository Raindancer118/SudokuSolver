package org.I23b_B5.cli;

import org.I23b_B5.io.Formatter;
import org.I23b_B5.io.IO;
import org.I23b_B5.model.Grid;
import org.I23b_B5.solver.RulesLawyer;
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

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class InteracterTest {

    @Mock private Formatter formatterMock;
    @Mock private Stats statsMock;
    @Mock private IO ioMock;
    @Mock private RulesLawyer rulesLawyerMock;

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
    //Testet die Hauptschleife der Anwendung.
    //Simuliert eine vollständige Benutzersitzung mit mehreren Befehlen.
    @Test
    public void testStartInteractiveLoop() {
        // 1. Arrange: Bereite eine Befehlssequenz vor
        String inputCommands =
                "stats\n" +
                        "solve a.in b.out\n" +
                        "exit\n";

        // Erstelle einen Interacter, der mit diesen Befehlen gespeist wird
        ByteArrayInputStream inputStream = new ByteArrayInputStream(inputCommands.getBytes());
        interacter = new Interacter(formatterMock, statsMock, ioMock, rulesLawyerMock, inputStream, consoleOut);

        // Mocke das Verhalten für alle erwarteten Aufrufe
        when(statsMock.formatSummary()).thenReturn("Statistik-Zusammenfassung");
        when(ioMock.readFile(Paths.get("a.in"))).thenReturn("0001" + "0".repeat(81)); // Eine Zeile

        // 2. Act: Starte die Hauptschleife
        interacter.startInteractiveLoop();

        // 3. Assert: Überprüfe, ob alle Befehle in der Kette ausgeführt wurden

        // Wurde "stats" ausgeführt?
        verify(statsMock, times(1)).formatSummary();
        assertTrue(outputStream.toString().contains("Statistik-Zusammenfassung"));

        // Wurde "solve" ausgeführt?
        verify(ioMock, times(1)).readFile(Paths.get("a.in"));
        verify(rulesLawyerMock, times(1)).solve(any(Grid.class), eq(statsMock));
        verify(statsMock, times(1)).saveSudoku(anyString());
        verify(formatterMock, times(1)).writeOutput("b.out", statsMock);

        // Wurde "exit" ausgeführt? (Keine weiteren Interaktionen)
        verifyNoMoreInteractions(ioMock, rulesLawyerMock, formatterMock);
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
        final String inputPathStr = "sudoku.in";
        final String outputPathStr = "output.out";
        // Simuliere eine Datei mit ZWEI Zeilen
        final String puzzleLine1 = "0001" + "0".repeat(81);
        final String puzzleLine2 = "0002" + "0".repeat(81);
        final String fileContent = puzzleLine1 + "\n" + puzzleLine2;
        when(ioMock.readFile(any(Path.class))).thenReturn(fileContent);
        // Mocke io.readFile
        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);
        // (Annahme: new Grid() funktioniert)

        // 1. Datei gelesen?
        ArgumentCaptor<Path> pathCaptor = ArgumentCaptor.forClass(Path.class);
        verify(ioMock, times(1)).readFile(pathCaptor.capture());
        assertEquals(inputPathStr, pathCaptor.getValue().toString());

        // Gelöst? (Prüfen, ob solve mit dem Grid UND den Stats aufgerufen wurde)
        verify(rulesLawyerMock, times(2)).solve(any(Grid.class), eq(statsMock));

        // Regeln gezählt?
        verify(statsMock, never()).addRuleCount(anyInt());

        // Sudokus in Stats gespeichert?
        verify(statsMock, times(2)).saveSudoku(anyString());

        // Status gespeichert?
        verify(statsMock, times(2)).recordStatus(anyString());

        // Finale Datei geschrieben? (EIN Mal am Ende)
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }


    //Testet 'solve' mit einer leeren Eingabedatei.
    @Test
    public void testHandleCommand_Solve_EmptyFile() {
        // 1. Arrange
        final String inputPathStr = "empty.in";
        final String outputPathStr = "output.out";

        when(ioMock.readFile(any(Path.class))).thenReturn(""); // Leerer String

        // 2. Act
        interacter.handleCommand("solve " + inputPathStr + " " + outputPathStr);

        // 3. Assert
        verify(ioMock, times(1)).readFile(any(Path.class)); // Datei wird gelesen

        // ABER: Es wird nie versucht, etwas zu lösen oder zu speichern
        verify(rulesLawyerMock, never()).solve(any(Grid.class), any(Stats.class));
        verify(statsMock, never()).saveSudoku(anyString());

        // Die (leere) Ausgabedatei wird trotzdem am Ende geschrieben
        verify(formatterMock, times(1)).writeOutput(eq(outputPathStr), eq(statsMock));
    }

    //Testet 'solve' mit ungültiger Anzahl von Argumenten.
    @Test
    public void testHandleCommand_Solve_InvalidArguments() {
        // 1. Act
        interacter.handleCommand("solve onlyOneArgument");

        // 2. Assert
        // Es sollte eine Fehlermeldung ausgegeben werden
        assertTrue(outputStream.toString().contains("Fehler"));

        // Es darf kein Lese- oder Schreibvorgang gestartet werden
        verifyNoMoreInteractions(ioMock, rulesLawyerMock, statsMock, formatterMock);
    }

    //Testet einen unbekannten Befehl.
    @Test
    public void testHandleCommand_UnknownCommand() {
        // 1. Act
        interacter.handleCommand("blablabla");

        // 2. Assert
        assertTrue(outputStream.toString().contains("Unbekannter Befehl"));
        verifyNoMoreInteractions(ioMock, rulesLawyerMock, statsMock, formatterMock);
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
