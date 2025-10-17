package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
public class FormatterTest {
    // ------------------------------------------------
    // Instance variables
    // ------------------------------------------------
    private final Path testIn = Path.of("test.in");
    private final Path testOut = Path.of("test.out");
    private final Path testWrongSudokuPath = Path.of("wrong.in");
    private final String testInText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";
    private final String testOutText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";
    private final String wrongSudokuContent = "00010300000000001950000080000608000600004008000010000200000600002800004190050000000700000";

    @Mock
    private IO mIO;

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
            Files.deleteIfExists(this.testOut);
            Files.deleteIfExists(this.testWrongSudokuPath);
            Logger.debug("FormatterTest: Creating new test files for formatter test");
            Files.writeString(this.testIn, testInText);
            Files.writeString(this.testOut, testOutText);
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
    }

    @Test
    public void testImportFormatting() {
        Logger.debug("------ FormatterTest: testImportFormatting ------");
        when(mIO.readFile(testIn)).thenReturn(testInText);
        mFormatter.getInput(this.testIn);
        Logger.debug("FormatterTest: Comparing formatted output with expected output.");
        assert mFormatter.getSudoku().equals("030000000000195000008000060800060000400800001000020000060000280000419005000000070");
        assert mFormatter.getNumber().equals("0001");
    }

    @Test
    public void testWrongSudokuFormat() {
        Logger.debug("------ FormatterTest: testWrongSudokuFormat ------");
        when(mIO.readFile(this.testWrongSudokuPath)).thenReturn(this.wrongSudokuContent);
        Logger.debug("FormatterTest: Reading content from file.");
        mFormatter.getInput(this.testWrongSudokuPath);
        assert mFormatter.getSudoku() == null;
        assert mFormatter.getNumber() == null;
    }
}
