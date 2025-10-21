package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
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
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
public class FormatterTest {
    // ------------------------------------------------
    // Instance variables
    // ------------------------------------------------
    private final Path testIn = Path.of("test.in");
    private final String testOut = "test.out";
    private final Path testWrongSudokuPath = Path.of("wrong.in");
    private final String testInText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";
    private final String testOutText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";
    private final String wrongSudokuContent = "00010300000000001950000080000608000600004008000010000200000600002800004190050000000700000";

    @Mock
    private IO mIO;
    @Mock
    private Stats mStats;
    @Mock
    private Grid mGrid;

    @InjectMocks
    private Formatter mFormatter = new Formatter(mIO);

    // ------------------------------------------------
    // Initialization Method
    // ------------------------------------------------
    @BeforeEach
    public void prepareFiles() {
        Logger.debug("------ FormatterTest: Preparing test files ------");
        try {
            Logger.debug("FormatterTest: Deleting old existing files");
            Files.deleteIfExists(this.testIn);
            Files.deleteIfExists(Path.of(this.testOut));
            Files.deleteIfExists(this.testWrongSudokuPath);
            Logger.debug("FormatterTest: Creating new test files for formatter test");
            Files.writeString(this.testIn, testInText);
            Files.writeString(Path.of(this.testOut), testOutText);
            Files.writeString(testWrongSudokuPath, wrongSudokuContent);
            Logger.debug("FormatterTest: Test files created");
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
    }

    // ------------------------------------------------
    // Test Methods
    // ------------------------------------------------
    @Test
    public void testExportFormatting() {
        Logger.debug("------ FormatterTest: testExportFormatting ------");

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

        // Mocking Grid and Stats methods
        Logger.debug("FormatterTest: Mocking needed Methods.");
        when(mStats.getSudokus()) .thenReturn(actualLines);
        when(mStats.getRulesCount()).thenReturn(500);
        when(mStats.getSolvedPuzzles()).thenReturn(1);
        when(mStats.getNotSolvedPuzzles()).thenReturn(1);
        when(mStats.getFailedPuzzles()).thenReturn(1);

        // Initializing ArgumentCaptors to capture IO writeFile parameters
        Logger.debug("FormatterTest: Initializing ArgumentCaptors.");
        ArgumentCaptor<String> dataCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Path> pathCaptor = ArgumentCaptor.forClass(Path.class);

        Logger.debug("FormatterTest: Calling writeOutput method.");
        mFormatter.writeOutput(testOut, mGrid, mStats);
        verify(mIO).writeFile(dataCaptor.capture(), pathCaptor.capture());
        String capturedData = dataCaptor.getValue();
        Path capturedPath = pathCaptor.getValue();
        Logger.debug("FormatterTest: Captured data: " + capturedData);
        Logger.debug("FormatterTest: Captured path: " + capturedPath.toString());
        assertEquals(expectedString,capturedData);
        assertEquals(testOut,capturedPath.toString());
    }

    @Test
    public void testImportFormatting() {
        Logger.debug("------ FormatterTest: testImportFormatting ------");
        String expectedSudoku = "030000000000195000008000060800060000400800001000020000060000280000419005000000070";
        String expectedNumber = "0001";
        when(mIO.readFile(testIn)).thenReturn(testInText);
        mFormatter.getInput(this.testIn);
        Logger.debug("FormatterTest: Comparing formatted output with expected output.");
        assertEquals(expectedSudoku,mFormatter.getSudoku());
        assertEquals(expectedNumber,mFormatter.getNumber());
    }

    @Test
    public void testWrongSudokuFormat() {
        Logger.debug("------ FormatterTest: testWrongSudokuFormat ------");
        when(mIO.readFile(this.testWrongSudokuPath)).thenReturn(this.wrongSudokuContent);
        Logger.debug("FormatterTest: Reading content from file.");
        mFormatter.getInput(this.testWrongSudokuPath);
        assertNull(mFormatter.getSudoku());
        assertNull(mFormatter.getNumber());
    }
}
