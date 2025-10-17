package org.I23b_B5.cli;

import org.I23b_B5.cli.Logger;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class LoggerTest {

    // Setting up the logger before tests by enabling debug mode.
    @BeforeEach
    public void setUp() {
        Logger.setDebugMode(true);
    }

    @Test
    public void testLog() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.log("This is a standard log message.");

        assertTrue(outContent.toString().contains("[LOG] This is a standard log message."));
    }

    @Test
    public void testInfo() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.info("This is an info message.");

        assertTrue(outContent.toString().contains("[INFO] This is an info message."));
    }

    @Test
    public void testError() {
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        Logger.error("This is an error message.");

        assertTrue(errContent.toString().contains("[ERROR] This is an error message."));
    }

    @Test
    public void testDebug() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        Logger.debug("This is a debug message.");

        assertTrue(outContent.toString().contains("[DEBUG] This is a debug message."));
    }

    @Test
    public void testDebugModeOff() {
        Logger.setDebugMode(false);
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        Logger.debug("Test");
        assertEquals("", outContent.toString());
    }
}
