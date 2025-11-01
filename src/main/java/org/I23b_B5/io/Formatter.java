package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Hilfsklasse zum Einlesen und Formatieren von Sudoku-Eingaben und zum
 * Schreiben von Ausgabe-Dateien basierend auf Statistikdaten.
 *
 * <p>Die Klasse verwendet ein IO-Objekt zum Lesen und Schreiben von Dateien
 * und stellt Methoden zum Parsen von Eingabezeilen sowie zum Erzeugen der
 * Ausgabedatei bereit.</p>
 */
public class Formatter {
    /**
     * Die ersten 4 Zeichen der eingelesenen Zeile; Kennung/Nummer des Sudokus.
     */
    private String number;

    /**
     * Der Sudoku-String (nach den ersten 4 Zeichen der Eingabezeile).
     */
    private String sudoku;

    /**
     * IO-Hilfsklasse zum Lesen und Schreiben von Dateien.
     * Dieses Feld wird über den Konstruktor gesetzt.
     */
    @SuppressWarnings("FieldMayBeFinal")
    private IO io; // This warning is not a warning; IntelliJ does not get that this variable can be set via the constructor.

    /**
     * Erzeugt einen Formatter mit einer bereitgestellten IO-Implementierung.
     *
     * @param io das IO-Objekt, das zum Lesen und Schreiben von Dateien verwendet wird.
     *           Dieser Konstruktor wurde entwickelt, um ein Injecting von Mocks zu ermöglichen.
     */
    public Formatter (IO io) {
        Logger.methodCall("------ Formatter-Constructor (IO io) ------");
        this.io = io;
    }

    /**
     * Erzeugt einen Formatter und initialisiert ein Standard-IO-Objekt.
     */
    public Formatter () {
        Logger.methodCall("------ Formatter-Constructor () ------");
        this.io = new IO();
    }

    /**
     * Schreibt die Ausgabe-Datei mit den in {@code stats} gesammelten Informationen.
     *
     * <p>Die Methode formatiert die in {@code stats} gespeicherten Sudoku-Strings,
     * erzeugt eine zusammenfassende Statistik und schreibt das Ergebnis in die
     * angegebene Datei.</p>
     *
     * @param filename Pfad/Name der Zieldatei als String
     * @param stats das Statistikobjekt, das die zu schreibenden Informationen liefert
     */
    public void writeOutput (String filename, Stats stats) {
        Logger.methodCall("------ Formatter: writeOutput("+filename+", Grid grid, Stats stats) ------");
        StringBuilder sudokus = new StringBuilder();
        for (String sudokuString : stats.getSudokus()) {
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
     * Liest die Eingabedatei von {@code path} und konvertiert jede Zeile in ein {@link Grid}.
     *
     * <p>Erwartetes Zeilenformat: die ersten 4 Zeichen enthalten die Nummer/ID,
     * der Rest ist der Sudoku-String. Bei fehlerhafter Länge oder nicht-numerischen
     * Zeichen werden Fehlermeldungen geloggt. Für Zeilen mit falscher Länge wird
     * kein {@link Grid}-Objekt erzeugt, sondern der String in {@link Stats} geschrieben </p>
     *
     * @param path Pfad zur Eingabedatei
     * @param stats Stats-Objekt zur Speicherung von Daten
     * @return Liste der erzeugten {@link Grid}-Objekte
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
        Logger.info("Formatter: getInput: Read" + returnGrids.size() + " Sudokus from file.");
        Logger.debug("");
        return returnGrids;
    }

    /**
     * Liefert die zuletzt eingelesene Sudoku-Nummer (die ersten 4 Zeichen der letzten Zeile).
     *
     * @return die Nummer als String oder {@code null}, wenn noch keine Zeile eingelesen wurde
     */
    public String getNumber() {
        Logger.methodCall("------ Formatter: getNumber() ------");
        return this.number;
    }

    /**
     * Liefert den zuletzt eingelesenen Sudoku-String (der Teil nach den ersten 4 Zeichen).
     *
     * @return der Sudoku-String oder {@code null}, wenn noch keine Zeile eingelesen wurde
     */
    public String getSudoku() {
        Logger.methodCall("------ Formatter: getSudoku() ------");
        return this.sudoku;
    }
}