package org.I23b_B5.model; // Muss im selben Paket wie Stats.java sein

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testet die Stats-Klasse.
 * Prüft die Zähler, die Speicherung von Rätsel-Strings und die
 * String-basierte Statusaufzeichnung.
 */
public class StatsTest {
    private Stats stats;

    // Methode stellt sicher, dass für jeden Test ein leeres Stats-Objekt erstellt wird,
    // um die Unabhängigkeit der Tests zu gewährleisten
    @BeforeEach
    public void setUp() {
        stats = new Stats();
    }

    // Prüft, ob ein neues Stats-Objekt korrekt mit Null-Werten initialisiert wird
    @Test
    public void testInitialState() {
        // Ein neues Stats-Objekt sollte 0 Zähler haben
        String expected = "0 Sudokus\n" +
                "0 gelöst\n" +
                "0 nicht gelöst\n" +
                "0 fehlerhaft\n" +
                "0 Regelanwendungen";
        assertEquals(expected, stats.formatSummary());
        // stellt sicher, dass die interne Liste der gespeicherten Strings leer ist
        assertTrue(stats.getSudokus().isEmpty(), "Die Rätselliste sollte anfangs leer sein.");
    }

    // Prüft, ob Regelanwendungen korrekt aufsummiert werden
    @Test
    public void testAddRuleCount() {
        stats.addRuleCount(50);
        stats.addRuleCount(100);
        // Wir prüfen das Ergebnis, indem wir die öffentliche API (formatSummary) testen
        assertTrue(
                stats.formatSummary().contains("150 Regelanwendungen"),
                "Die Regelanzahl sollte korrekt summiert werden."
        );
    }

    // prüft, ob die Klasse Strings speichern kann und diese korrekt wieder abrufbar sind
    @Test
    public void testAddAndGetSudokuStrings() {
        String puzzle1 = "0001...gelöst";
        String puzzle2 = "0002...nicht gelöst";
        // Aktion
        stats.saveSudoku(puzzle1);
        stats.saveSudoku(puzzle2);
        // Prüfung
        List<String> results = stats.getSudokus();
        assertEquals(2, results.size(), "Zwei Strings sollten hinzugefügt worden sein.");
        assertEquals(puzzle1, results.get(0), "Der erste String ist korrekt.");
        assertEquals(puzzle2, results.get(1), "Der zweite String ist korrekt.");
        // Die Zusammenfassung sollte auch die Gesamtzahl (2) widerspiegeln
        assertTrue(stats.formatSummary().contains("2 Sudokus"));
    }

    // Prüft, ob die Zähler für die verschiedenen Lösungsergebnisse korrekt aktualisiert werden
    @Test
    public void testRecordStatus_WithString() {
        // Testet die String-basierte Hilfsmethode
        stats.recordStatus("gelöst");
        stats.recordStatus("nicht gelöst");
        stats.recordStatus("nicht gelöst");
        stats.recordStatus("fehlerhaft");
        stats.recordStatus(null);
        stats.recordStatus("ungültiger_string");

        // Prüft die korrekte Zählung für jeden Status
        String summary = stats.formatSummary();
        assertTrue(summary.contains("1 gelöst"), "Sollte 1 gelöstes Rätsel zählen.");
        assertTrue(summary.contains("2 nicht gelöst"), "Sollte 2 nicht gelöste Rätsel zählen.");
        assertTrue(summary.contains("1 fehlerhaft"), "Sollte 1 fehlerhaftes Rätsel zählen.");
    }

    // Prüft die exakte formatierte Ausgabe
    @Test
    public void testFormatSummary_FullExample() {
        // Simuliert einen vollen Durchlauf
        stats.addRuleCount(500);

        stats.saveSudoku("0001...gelöst");
        stats.recordStatus("gelöst");

        stats.saveSudoku("0002...nicht gelöst");
        stats.recordStatus("nicht gelöst");

        stats.saveSudoku("0003...fehlerhaft");
        stats.recordStatus("fehlerhaft");

        String expected = "3 Sudokus\n" +
                "1 gelöst\n" +
                "1 nicht gelöst\n" +
                "1 fehlerhaft\n" +
                "500 Regelanwendungen";

        assertEquals(expected, stats.formatSummary(), "Die finale Zusammenfassung ist exakt wie gefordert.");
    }
}