package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.nio.file.Path;

/**
 * The Formatter class is responsible for taking input from IO class, formatting it into a Grid object,
 * and formatting output from Stats object into a string for writing to a file.
 */

public class Formatter {
    private String number;
    private String sudoku;
    private IO io; // This warning is not a warning; IntelliJ does not get that this variable can be set via the constructor.

    /**
     * Constructor that accepts an IO instance.
     * @param io The IO instance to be used for file operations.
     */
    public Formatter (IO io) {
        Logger.debug("------ Formatter-Constructor (IO io) ------");
        this.io = io;
    }

    /**
     * Default constructor that initializes a new IO instance.
     */
    public Formatter () {
        Logger.debug("------ Formatter-Constructor () ------");
        this.io = new IO();
    }

    /**
     * Formats the output from Stats and writes it to a file.
     * @param path The name of the file to write the output to.
     * @param stats    The Stats object containing the data to be formatted and written.
     */
    public void writeOutput (String path, Stats stats) {
        Logger.debug("------ Formatter: writeOutput("+ path +", Grid grid, Stats stats) ------");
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
        io.writeFile(output, Path.of(path));
    }

    /**
     * Reads input from a file, formats it into a Grid object.
     * Outputs the formatted number and sudoku.
     * @param path The path to the input file.
     * @return A Grid object containing the formatted number and sudoku.
     */
    public Grid getInput (Path path) {      // the Grid output currently throws a warning since its never being used, but when interacter is done, it will handle it.
        Logger.debug("------ Formatter: getInput("+path.toString()+") ------");
        String input = io.readFile(path);
        Logger.debug("Formatter: Read input: " + input + " from file.");
        this.number = input.substring(0, 4);
        Logger.debug("Formatter: Number has been formatted to: " + this.number);
        this.sudoku = input.substring(4);
        Logger.debug("Formatter: Sudoku has been formatted to: " + this.sudoku);
        Grid returnGrid = new Grid(this.number,this.sudoku);
        if (input.length() != 85) {
            Logger.error("Formatter: Input length is incorrect. Expected 85 characters but got " + input.length());
            returnGrid.setStatus(2);
        }
        Logger.debug("");
        return returnGrid;
    }

    /**
     * Getter for the formatted number.
     * @return The formatted number as a String.
     */
    public String getNumber() {
        Logger.debug("------ Formatter: getNumber() ------");
        return this.number;
    }

    /**
     * Getter for the formatted sudoku.
     * @return The formatted sudoku as a String.
     */
    public String getSudoku() {
        Logger.debug("------ Formatter: getSudoku() ------");
        return this.sudoku;
    }
}