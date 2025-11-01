package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unittests für die Hilfsklasse `IO`.
 *
 * <p>Diese Tests überprüfen die grundlegenden Datei-Ein\/Ausgabe-Operationen:
 * - `writeFile` erzeugt Dateien und schreibt Inhalte
 * - `readFile` liest Dateien zeilenweise ein</p>
 *
 * Hinweise:
 * - Tests benutzen reale temporäre Dateien im Projektverzeichnis; Dateien werden
 *   von den Tests erzeugt und sollten nach Testlauf entfernt werden.
 * - Logging erfolgt über {@link org.I23b_B5.cli.Logger} und dient der Fehlersuche.
 */
public class IOTest {

    /**
     * Vorbereitende Methode, ausgeführt vor jedem Test.
     * Aktuell keine globale Initialisierung notwendig; Platzhalter für spätere Setups.
     */
    @BeforeEach
    public void setup() {

    }

    // ---------------------------------------------------
    // Tests: Ausgabe (writeFile)
    // ---------------------------------------------------

    /**
     * Prüft, ob `writeFile` eine Datei am angegebenen Pfad anlegt.
     *
     * Verhalten:
     * - Erzeugt eine Datei `test.out` mit dem Inhalt "Test".
     * - Erwartung: Die Datei existiert nach dem Aufruf.
     *
     * Nebenwirkungen:
     * - Schreibzugriff auf das Dateisystem.
     */
    @Test
    public void testCreateFile() {
        Logger.debug("------- testCreateFile -------");
        IO io = new IO();
        Path path = Path.of("test.out");
        Logger.debug("Writing test file...");
        io.writeFile("Test", path); // schreibt die Datei
        Logger.debug("Checking if test file exists...");
        assertTrue(java.nio.file.Files.exists(path)); // Datei muss existieren
    }

    /**
     * Prüft, ob `writeFile` den erwarteten Text korrekt in die Datei schreibt.
     *
     * Ablauf:
     * - Schreibt `testData` in `test.out`.
     * - Liest die Datei anschließend mit `Files.readString` und vergleicht Inhalte.
     *
     * Nebenwirkungen:
     * - Schreib- und Lesezugriff auf das Dateisystem.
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
     * Überprüft, dass `writeFile` im Falle von `null`-Daten nicht stillschweigend
     * eine Datei mit Inhalt erstellt.
     *
     * Erwartung:
     * - Nach Aufruf von `writeFile(null, path)` existiert `nullData.out` nicht.
     *
     * Hinweis:
     * - Je nach Implementierung kann ein NPE auftreten; der Test fängt Exceptions
     *   und prüft letztlich nur das Nichtvorhandensein der Datei.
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
    // Tests: Eingabe (readFile)
    // ---------------------------------------------------

    /**
     * Prüft, dass `readFile` den Inhalt einer Datei korrekt zeilenweise liefert.
     *
     * Ablauf:
     * - Erstellt `test.in` mit einer einzigen Zeile.
     * - Ruft `readFile` auf und vergleicht die erste gelesene Zeile mit der Erwartung.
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
     * Prüft das Fehlverhalten von `readFile` für nicht existierende Dateien.
     *
     * Erwartung:
     * - `readFile` gibt eine leere Liste zurück und wirft keine Exception.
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
