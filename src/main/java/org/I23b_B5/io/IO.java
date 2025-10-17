package org.I23b_B5.io;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import org.I23b_B5.cli.Logger;

public class IO {

    public void writeFile(String data, Path path) {
        try {
            Logger.debug("Attempting to write to file: " + path.toString());
            FileOutputStream fos = new FileOutputStream(path.toFile());
            fos.write(data.getBytes());
            fos.close();
            Logger.info("Wrote data to file.");
            Logger.debug("Wrote: " + data);
        } catch (IOException e) {
            Logger.error("Failed to write to file: " + e.getMessage());
        }
    }

    public String readFile(Path path) {
        String content = "";
        return content;
    }
}
