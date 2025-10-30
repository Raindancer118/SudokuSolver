package org.I23b_B5.io;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;

import org.I23b_B5.cli.Logger;

/**
 * The `IO` class provides utility methods for reading from and writing to files.
 * It uses the `Logger` class to log debug, info, and error messages.
 */
public class IO {

    /**
     * Writes the given data to the specified file path.
     *
     * @param data The string data to be written to the file.
     * @param path The `Path` object representing the file location.
     * @throws IOException If an I/O error occurs while writing to the file.
     */
    public void writeFile(String data, Path path) {
        Logger.methodCall("------ IO: writeFile() ------");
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
     * Reads the content of the specified file and returns it as an `ArrayList` of strings.
     *
     * @param path The `Path` object representing the file location.
     * @return An `ArrayList` containing the lines of the file as strings.
     * @throws IOException If an I/O error occurs while reading the file.
     */
    public ArrayList<String> readFile(Path path) {
        Logger.methodCall("------ IO: readFile() ------");
        ArrayList<String> content = new ArrayList<>();
        try {
            Logger.debug("Attempting to read data from: " + path.toString());
            content = (ArrayList<String>) Files.readAllLines(path);
            Logger.debug("Read: " + content);
        } catch (Exception e) {
            Logger.error("Failed to read data: " + e.getMessage());
        }
        return content;
    }
}
