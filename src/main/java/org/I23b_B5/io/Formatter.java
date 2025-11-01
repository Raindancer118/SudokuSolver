// language: java
package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Helferklasse zum Einlesen von Sudoku-Zeilen und zum Schreiben formatierter Ausgabedateien.
 *
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Parsen von Eingabezeilen im projektspezifischen Format (erste 4 Zeichen = Nummer, Rest = Sudoku-String).</li>
 *   <li>Erzeugen von {@link Grid}-Instanzen für korrekte Zeilen und Ablage fehlerhafter Zeilen in {@link Stats}.</li>
 *   <li>Erstellen einer zusammengefassten Ausgabedatei aus Informationen in {@link Stats} und Schreiben über ein {@link IO}-Objekt.</li>
 * </ul>
 * </p>
 *
 * Hinweise:
 * <ul>
 *   <li>Diese Klasse verwendet intern das {@link Logger}-Utility und kann Systemausgaben erzeugen (Debug/Info/Error).</li>
 *   <li>Das Feld {@code io} wird über den Konstruktor injiziert, um Unit-Tests zu erleichtern.</li>
 *   <li>Bei Sortierung von {@code stats.getSudokus()} wird eine veränderliche Kopie angelegt, da die Ursprungsliste unveränderlich sein kann.</li>
 * </ul>
 */
public class Formatter {
    /**
     * Die ersten 4 Zeichen der zuletzt verarbeiteten Eingabezeile; ID/Nummer des Sudokus.
     */
    private String number;

    /**
     * Der Sudoku-String (der Teil nach den ersten 4 Zeichen) der zuletzt verarbeiteten Zeile.
     */
    private String sudoku;

    /**
     * IO-Hilfsklasse zum Lesen und Schreiben von Dateien. Wird über den Konstruktor gesetzt
     * (erlaubt Mock-Injection für Tests).
     */
    @SuppressWarnings("FieldMayBeFinal")
    private IO io; // Dieses Feld wird im Konstruktor gesetzt; IntelliJ meldet hier fälschlich eine Warnung.

    /**
     * Erzeugt einen Formatter mit der angegebenen IO-Implementierung.
     *
     * @param io das IO-Objekt zum Lesen/Schreiben (kann ein Mock in Tests sein)
     */
    public Formatter (IO io) {
        Logger.methodCall("------ Formatter-Constructor (IO io) ------");
        this.io = io;
    }

    /**
     * Erzeugt einen Formatter mit einer Standard-IO-Implementierung.
     */
    public Formatter () {
        Logger.methodCall("------ Formatter-Constructor () ------");
        this.io = new IO();
    }

    /**
     * Schreibt die Ausgabedatei auf Basis des übergebenen {@link Stats}-Objekts.
     *
     * <p>Verhalten:
     * <ul>
     *   <li>Erzeugt eine veränderliche Kopie der von {@code stats.getSudokus()} gelieferten Liste,
     *       sortiert diese nach den ersten 4 Zeichen (ID) und baut daraus den Dateiinhalt.</li>
     *   <li>Die Methode loggt Debug-Informationen und ruft {@link IO#writeFile(String, Path)} auf.</li>
     * </ul>
     * </p>
     *
     * Gründe für defensive Kopie:
     * <ul>
     *   <li>Tests oder Implementierungen von {@code Stats} können eine unveränderliche Liste (z.\u200bB. {@code List.of(...)})
     *       zurückgeben; Aufruf von {@code sort()} würde dann eine {@link UnsupportedOperationException} auslösen.</li>
     * </ul>
     *
     * @param filename Zielpfad / Dateiname als String
     * @param stats Statistik-Objekt, das Sudoku-Zeilen und Zähler liefert
     */
    public void writeOutput (String filename, Stats stats) {
        Logger.methodCall("------ Formatter: writeOutput("+filename+", Grid grid, Stats stats) ------");
        StringBuilder sudokus = new StringBuilder();
        // mutable copy erstellen, weil stats.getSudokus() ggf. eine unveränderliche Liste zurückgibt
        List<String> sudokuList = new ArrayList<>(stats.getSudokus());
        sudokuList.sort(Comparator.comparing(s -> s.substring(0,4)));
        for (String sudokuString : sudokuList) {
            Logger.debug("Formatter: Sudoku from stats: " + sudokuString);
            sudokus.append(sudokuString).append("\n");
        }
        String solved = stats.getSolvedPuzzles() + " gelöst";
        String notSolved = stats.getNotSolvedPuzzles() + " nicht gelöst";
        String wrong = stats.getFailedPuzzles() + " fehlerhaft";
        int total = stats.getFailedPuzzles() + stats.getNotSolvedPuzzles() + stats.getSolvedPuzzles();
        String rules = stats.getRulesCount() + " Regelanwendungen";
        String output = sudokus.toString() + total + " Sudokus\n" + solved + "\n" + notSolved + "\n" + wrong + "\n" + rules;
        Logger.debug("Formatter: Writing the following to file:\n" + output);
        io.writeFile(output, Path.of(filename));
    }

    /**
     * Liest die Eingabedatei und konvertiert jede Zeile in ein {@link Grid}, sofern die Zeile gültig ist.
     *
     * <p>Erwartetes Zeilenformat:
     * <ul>
     *   <li>Gesamtlänge: 85 Zeichen (erste 4 Zeichen = Nummer, danach 81 Zeichen Sudoku-String)</li>
     *   <li>Nur Ziffern zulässig (RegExp: {@code \d+})</li>
     * </ul>
     * Ungültige Zeilen werden nicht als {@link Grid} zurückgegeben, sondern mit {@link Stats#saveSudoku(String)}
     * markiert und als fehlerhaft gezählt ({@link Stats#recordFailedPuzzle()}).</p>
     *
     * Nebenwirkungen:
     * <ul>
     *   <li>Log-Ausgaben mittels {@link Logger} (Fehler- und Debug-Meldungen)</li>
     *   <li>Änderung des übergebenen {@code stats}-Objekts bei fehlerhaften Zeilen</li>
     * </ul>
     *
     * @param path Pfad zur Eingabedatei
     * @param stats Stats-Objekt zur Speicherung fehlerhafter Zeilen und Zähler
     * @return Liste der erzeugten {@link Grid}-Objekte (nur für gültige Zeilen)
     */
    public List<Grid> getInput (Path path, Stats stats) {
        Logger.methodCall("------ Formatter: getInput(" + path.toString() + ") ------");
        ArrayList<String> input = io.readFile(path);
        List<Grid> returnGrids = new ArrayList<>();
        for (String line : input) {
            boolean incorrect = false;
            Logger.debug("Formatter: Read line: " + line + " from file.");
            this.number = line.substring(0, 4);
            Logger.debug("Formatter: Number has been formatted to: " + this.number);
            this.sudoku = line.substring(4);
            Logger.debug("Formatter: Sudoku has been formatted to: " + this.sudoku);
            Logger.printGrid(this.sudoku);
            Grid returnGrid;
            if (line.length() != 85) {
                Logger.error("Formatter: Input length is incorrect. Expected 85 characters but got " + line.length());
                incorrect = true;
            }
            if (!line.matches("\\d+")) {
                Logger.error("Formatter: Input contains non-digit characters. Sudoku String can only contain digits.");
                incorrect = true;
            }
            if (!incorrect) {
                returnGrid = new Grid(this.number, this.sudoku);
                returnGrids.add(returnGrid);
            } else {
                stats.saveSudoku(line + " fehlerhaft");
                stats.recordFailedPuzzle();
            }
        }
        Logger.info("Formatter: getInput: Read " + returnGrids.size() + " Sudokus from file.");
        Logger.debug("");
        return returnGrids;
    }

    /**
     * Liefert die zuletzt eingelesene Sudoku-Nummer (erste 4 Zeichen der letzten Zeile).
     *
     * @return Nummer als String oder {@code null}, wenn noch keine Zeile eingelesen wurde
     */
    public String getNumber() {
        Logger.methodCall("------ Formatter: getNumber() ------");
        return this.number;
    }

    /**
     * Liefert den zuletzt eingelesenen Sudoku-String (Teil nach den ersten 4 Zeichen).
     *
     * @return Sudoku-String oder {@code null}, wenn noch keine Zeile eingelesen wurde
     */
    public String getSudoku() {
        Logger.methodCall("------ Formatter: getSudoku() ------");
        return this.sudoku;
    }
}
