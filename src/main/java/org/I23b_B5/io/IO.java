package org.I23b_B5.io;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import org.I23b_B5.cli.Logger;

/**
 * The IO class is responsible for reading from and writing to files.
 * It works closely with the Formatter class to handle file operations.
 */

public class IO {

    /**
     * Writes the given data to the specified file path.
     * @param data The data to be written to the file.
     * @param path The path of the file where data should be written.
     */
    public void writeFile(String data, Path path) {
        try {
            Logger.debug("Attempting to write to file: " + path.toString());
            Files.writeString(path, data);
            Logger.info("Wrote data to file.");
            Logger.debug("Wrote: " + data);
        } catch (IOException e) {
            Logger.error("Failed to write to file: " + e.getMessage());
        }
    }

    /**
     * Reads and returns the content of the specified file path as a string.
     * @param path The path of the file to be read.
     * @return The content of the file as a string.
     */
    public String readFile(Path path) {
        String content = "";
        try {
            Logger.debug("Attempting to read data from: " + path.toString());
            content = Files.readString(path);
            Logger.debug("Read: " + content);
        } catch (Exception e) {
            Logger.error("Failed to read data: " + e.getMessage());
        }
        return content;
    }
}
