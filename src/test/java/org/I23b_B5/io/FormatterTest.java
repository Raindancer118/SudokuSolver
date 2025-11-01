package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
public class FormatterTest {
    // ------------------------------------------------
    // Instanzvariablen
    // ------------------------------------------------
    // Pfade und Testdaten, die in den Tests verwendet werden
    private final Path testIn = Path.of("test.in");
    private final String testOut = "test.out";
    private final Path testWrongSudokuPath = Path.of("wrong.in");
    // Beispiel eines gültigen 81-stelligen Sudoku-Strings für Importtests
    private final String testInText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";

    // Mockito-Mocks, um IO, Stats und Grid zu isolieren
    @Mock
    private IO mIO;
    @Mock
    private Stats mStats;

    // Formatter-Instanz mit injiziertem Mock-IO, verhindert echte Dateizugriffe
    @InjectMocks
    private Formatter mFormatter = new Formatter(mIO);

    // ------------------------------------------------
    // Initialisierung
    // ------------------------------------------------
    @BeforeEach
    public void prepareFiles() {
        // Erzeugt temporäre Testdateien auf dem Dateisystem, damit Tests mit Files.* arbeiten können.
        Logger.debug("------ FormatterTest: Preparing test files ------");
        try {
            Logger.debug("FormatterTest: Deleting old existing files");
            Files.deleteIfExists(this.testIn);
            Files.deleteIfExists(Path.of(this.testOut));
            Files.deleteIfExists(this.testWrongSudokuPath);
            Logger.debug("FormatterTest: Creating new test files for formatter test");
            // Schreibe kleine Testdateien, die in einigen Tests verwendet werden
            Files.writeString(this.testIn, testInText);
            // Beispielinhalt für den Exporttest
            String testOutText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";
            Files.writeString(Path.of(this.testOut), testOutText);
            // Beispiel eines fehlerhaften Strings (falsche Länge)
            String wrongSudokuContent = "00010300000000001950000080000608000600004008000010000200000600002800004190050000000700000";
            Files.writeString(testWrongSudokuPath, wrongSudokuContent);
            Logger.debug("FormatterTest: Test files created");
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
    }

    // ------------------------------------------------
    // Testmethoden
    // ------------------------------------------------
    @Test
    public void testExportFormatting() {
        Logger.debug("------ FormatterTest: testExportFormatting ------");

        // Erwartete Ausgabelinien, die von Formatter.writeOutput aus Stats zusammengesetzt werden sollten
        List<String> expectedLines = List.of(
                "0001123456789123456789123456789123456789123456789123456789123456789123456789123456789 gelöst",
                "0002123456789123456789123456789123456789123456789123456789123456789123456789123456789 nicht gelöst",
                "000312345678912345678912345678912345678912345678912345678912345678912345678912345678X fehlerhaft",
                "3 Sudokus",
                "1 gelöst",
                "1 nicht gelöst",
                "1 fehlerhaft",
                "500 Regelanwendungen"
        );
        String expectedString = String.join("\n", expectedLines);
        Logger.debug("Expecting: \n" + expectedString + "\n ------------------------------");
        List<String> actualLines = List.of(
                "0001123456789123456789123456789123456789123456789123456789123456789123456789123456789 gelöst",
                "0002123456789123456789123456789123456789123456789123456789123456789123456789123456789 nicht gelöst",
                "000312345678912345678912345678912345678912345678912345678912345678912345678912345678X fehlerhaft"
        );

        // Mock-Verhalten von Stats vorbereiten
        Logger.debug("FormatterTest: Mocking needed Methods.");
        when(mStats.getSudokus()) .thenReturn(actualLines);
        when(mStats.getRulesCount()).thenReturn(500);
        when(mStats.getSolvedPuzzles()).thenReturn(1);
        when(mStats.getNotSolvedPuzzles()).thenReturn(1);
        when(mStats.getFailedPuzzles()).thenReturn(1);

        // ArgumentCaptors, um die an IO.writeFile übergebenen Argumente abzufangen
        Logger.debug("FormatterTest: Initializing ArgumentCaptors.");
        ArgumentCaptor<String> dataCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Path> pathCaptor = ArgumentCaptor.forClass(Path.class);

        Logger.debug("FormatterTest: Calling writeOutput method.");
        // Methode aufrufen — erwartet wird, dass IO.writeFile mit dem formatierten Text aufgerufen wird
        mFormatter.writeOutput(testOut, mStats);
        verify(mIO).writeFile(dataCaptor.capture(), pathCaptor.capture());
        String capturedData = dataCaptor.getValue();
        Path capturedPath = pathCaptor.getValue();
        Logger.debug("FormatterTest: Captured data: " + capturedData);
        Logger.debug("FormatterTest: Captured path: " + capturedPath.toString());
        // Vergleiche Ergebnis mit Erwartung
        assertEquals(expectedString,capturedData);
        assertEquals(testOut,capturedPath.toString());
    }

    @Test
    public void testImportFormatting() {
        Logger.debug("------ FormatterTest: testImportFormatting ------");
        // Erwartete Teile nach dem Parsen einer Eingabezeile:
        // - expectedSudoku: 81-stelliger Sudoku-Teil (nach den ersten 4 Zeichen)
        // - expectedNumber: die ersten 4 Zeichen der Zeile
        String expectedSudoku = "030000000000195000008000060800060000400800001000020000060000280000419005000000070";
        String expectedNumber = "0001";
        // Mock IO.readFile so dass eine einzelne Zeile zurückgegeben wird
        when(mIO.readFile(testIn)).thenReturn(new ArrayList<>(List.of(testInText)));
        // getInput parst die Zeile und setzt interne Felder number und sudoku
        mFormatter.getInput(this.testIn, mStats);
        Logger.debug("FormatterTest: Comparing formatted output with expected output.");
        // Überprüfe, ob die geparsten Werte den Erwartungen entsprechen
        assertEquals(expectedSudoku, mFormatter.getSudoku());
        assertEquals(expectedNumber, mFormatter.getNumber());
    }
}
