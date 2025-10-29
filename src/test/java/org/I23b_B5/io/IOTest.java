package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the `IO` class, which provides methods for file input and output operations.
 * This test class verifies the functionality of the `writeFile` and `readFile` methods.
 */
public class IOTest {

    /**
     * Sets up the test environment before each test method is executed.
     * Currently, this method does not perform any setup operations.
     */
    @BeforeEach
    public void setup() {

    }

    // ---------------------------------------------------
    // Tests for Output Methods
    // ---------------------------------------------------

    /**
     * Tests if the `writeFile` method creates a file at the specified path.
     * Verifies that the file exists after the method is called.
     */
    @Test
    public void testCreateFile() {
        Logger.debug("------- testCreateFile -------");
        IO io = new IO();
        Path path = Path.of("test.out");
        Logger.debug("Writing test file...");
        io.writeFile("Test", path); // Writes data to file to create the file
        Logger.debug("Checking if test file exists...");
        assertTrue(java.nio.file.Files.exists(path)); // Checks if file exists
    }

    /**
     * Tests if the `writeFile` method writes the correct content to the file.
     * Verifies that the content of the file matches the expected data.
     */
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

    /**
     * Verifies that the `writeFile` method handles null data gracefully.
     * Ensures that no file is created and an error is logged.
     */
    @Test
    public void writeFileHandlesNullData() {
        Logger.debug("------- writeFileHandlesNullData -------");
        IO io = new IO();
        Path path = Path.of("nullData.out");
        try {
            io.writeFile(null, path);
        } catch (Exception e) {
            Logger.error(e.getMessage());
        }
        assertFalse(Files.exists(path));
    }

    // ---------------------------------------------------
    // Tests for Input Methods
    // ---------------------------------------------------

    /**
     * Tests if the `readFile` method reads the content of a file correctly.
     * Verifies that the data read from the file matches the expected data.
     */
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

    /**
     * Verifies that the `readFile` method handles non-existent files gracefully.
     * Ensures that an empty list is returned and an error is logged.
     */
    @Test
    public void readFileHandlesNonExistentFile() {
        Logger.debug("------- readFileHandlesNonExistentFile -------");
        IO io = new IO();
        Path nonExistentPath = Path.of("nonexistent.in");
        ArrayList<String> content = io.readFile(nonExistentPath);
        assertTrue(content.isEmpty());
    }
}
