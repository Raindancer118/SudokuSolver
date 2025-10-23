package org.I23b_B5.io;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import org.I23b_B5.cli.Logger;

public class IO {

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
