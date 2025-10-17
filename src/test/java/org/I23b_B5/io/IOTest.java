package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class IOTest {
    @BeforeEach
    public void setup() {

    }

    // Method tests it file for output is actually created.
    @Test
    public void testCreateFile() {
        IO io = new IO();
        Logger.debug("Writing test file...");
        io.writeFile("Test", Path.of("test.out")); // Writes data to file to be create file
        Logger.debug("Checking if test file exists...");
        assertTrue(java.nio.file.Files.exists(Path.of("test.out"))); // Checks if file exists
    }

    // Method tests if text in written file is correct.
    @Test
    public void testWrittenFileContent() {
        IO io = new IO();
        String testData = "Test";
        Path testPath = Path.of("test.out");
        Logger.debug("Writing test file...");
        try {
            io.writeFile(testData, testPath);
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
        try {
            Logger.debug("Reading data from test file...");
            String actualData = Files.readString(testPath);
            Logger.debug("Comparing with expected data...");
            assertEquals(testData, actualData);
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
    }
}
