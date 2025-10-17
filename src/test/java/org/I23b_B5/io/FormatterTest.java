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

    private Path testIn = Path.of("test.in");
    private Path testOut = Path.of("test.out");
    private String testInText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";
    private String testOutText = "0001030000000000195000008000060800060000400800001000020000060000280000419005000000070";

    @Mock
    private IO mIO;

    @InjectMocks
    private Formatter mFormatter;

    @BeforeEach
    public void prepareFiles() {
        try {
            Logger.debug("Deleting old existing files");
            Files.deleteIfExists(this.testIn);
            Files.deleteIfExists(this.testOut);
            Logger.debug("Creating new test files for formatter test");
            Files.writeString(this.testIn, testInText);
            Files.writeString(this.testOut, testOutText);
            Logger.debug("Test files created");
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
    }

    @Test
    public void testExportFormatting() {

    }

    @Test
    public void testImportFormatting() {
        Path testPath = Path.of("test.in");
        when(mIO.readFile(testPath)).thenReturn(testInText);
        mFormatter.getInput(this.testIn);
        assert mFormatter.getSudoku().equals("030000000000195000008000060800060000400800001000020000060000280000419005000000070");
        assert mFormatter.getNumber().equals("0001");
    }
}
