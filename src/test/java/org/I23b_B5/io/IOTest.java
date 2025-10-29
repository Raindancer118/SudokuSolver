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

    // ---------------------------------------------------
    // Tests for Output Methods
    // ---------------------------------------------------

    // Method tests it file for output is actually created.
    @Test
    public void testCreateFile() {
        Logger.debug("------- testCreateFile -------");
        IO io = new IO();
        Path path = Path.of("test.out");
        Logger.debug("Writing test file...");
        io.writeFile("Test", path); // Writes data to file to be create file
        Logger.debug("Checking if test file exists...");
        assertTrue(java.nio.file.Files.exists(path)); // Checks if file exists
    }

    // Method tests if text in written file is correct.
    @Test
    public void testWrittenFileContent() {
        Logger.debug("------- testWrittenFileContent -------");
        IO io = new IO();
        String testData = "Test";
        Path path = Path.of("test.out");
        Logger.debug("Writing test file...");
        try {
            io.writeFile(testData, path);
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
        try {
            Logger.debug("Reading data from test file...");
            String actualData = Files.readString(path);
            Logger.debug("Read: " + actualData);
            Logger.debug("Comparing with expected data...");
            assertEquals(testData, actualData);
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
    }

    // ---------------------------------------------------
    // Tests for Input Methods
    // ---------------------------------------------------

    // Method tests if file data is read properly.
    @Test
    public void testReadFile() {
        Logger.debug("------- testReadFile -------");
        String expectedData = "Test";
        Path path = Path.of("test.in");
        try {
            Logger.debug("Creating file with: " + expectedData);
            Files.writeString(path, expectedData);
            IO io = new IO();
            Logger.debug("Reading data from test file...");
            String actualData = io.readFile(path).get(0);
            Logger.debug("Read: " + actualData);
            Logger.debug("Comparing with expected data...");
            assertEquals(expectedData, actualData);
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
    }
}
