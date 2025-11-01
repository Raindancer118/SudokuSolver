package org.I23b_B5.io;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;

import org.I23b_B5.cli.Logger;

/**
 * Hilfs-Klasse für einfache Datei-Ein-/Ausgabeoperationen.
 *
 * <p>Diese Klasse bietet Methoden zum Schreiben eines Strings in eine Datei und
 * zum Einlesen aller Zeilen einer Datei. Fehler beim Lesen/Schreiben werden
 * intern abgefangen und über {@link org.I23b_B5.cli.Logger} protokolliert;
 * Ausnahmen werden nicht geworfen.</p>
 */
public class IO {

    /**
     * Schreibt den übergebenen Text in die angegebene Datei.
     *
     * <p>Die Methode protokolliert den Schreibversuch und das geschriebene
     * Ergebnis mit {@link Logger}. Treten beim Schreiben I/O-Fehler auf, so
     * werden diese gefangen und als Fehler geloggt; die Methode wirft keine
     * Ausnahme weiter.</p>
     *
     * Nebenwirkungen:
     * - Protokollausgaben via {@link Logger}
     * - Schreibzugriff auf das Dateisystem
     *
     * @param data Der zu schreibende Text
     * @param path Zielpfad als {@link Path}
     */
    public void writeFile(String data, Path path) {
        Logger.methodCall("------ IO: writeFile() ------");
        try {
            Logger.debug("Attempting to write to file: " + path.toString());
            Files.writeString(path, data);
            Logger.info("Wrote data to file: " + path);
            Logger.debug("Wrote: \n" + data);
        } catch (IOException e) {
            Logger.error("Failed to write to file: " + e.getMessage());
        }
    }

    /**
     * Liest alle Zeilen der angegebenen Datei und liefert sie als {@link ArrayList}.
     *
     * <p>Bei Erfolg enthält die zurückgegebene Liste jede Zeile der Datei als
     * eigenes String-Element. Führt ein Fehler beim Lesen zu einer Exception,
     * so wird dieser Fehler geloggt und eine leere {@link ArrayList} zurückgegeben.</p>
     *
     * Nebenwirkungen:
     * - Protokollausgaben via {@link Logger}
     * - Lesezugriff auf das Dateisystem
     *
     * @param path Pfad zur einzulesenden Datei als {@link Path}
     * @return Eine {@link ArrayList} mit den Zeilen der Datei; bei Fehlern eine leere Liste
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
