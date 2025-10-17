package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;

import java.nio.file.Path;

public class Formatter {
    private String number;
    private String sudoku;
    private IO io;

    public Formatter (IO io) {
        Logger.debug("------ Formatter-Constructor (IO io) ------");
        this.io = io;
    }

    public Formatter () {
        Logger.debug("------ Formatter-Constructor () ------");
        this.io = new IO();
    }

    public void writeOutput (String filename) {

    }

    public void getInput (Path path) {
        Logger.debug("------ Formatter: getInput("+path.toString()+") ------");
        String input = io.readFile(path);
        Logger.debug("Formatter: Read input: " + input + " from file.");
        if (input.length() != 85) {
            Logger.error("Formatter: Input length is incorrect. Expected 85 characters but got " + input.length());
            this.sudoku = null;
            this.number = null;
            Logger.debug("Formatter: Set both number and sudoku to null. Ending method.");
            return;
        }
        this.number = input.substring(0, 4);
        Logger.debug("Formatter: Number has been formatted to: " + this.number);
        this.sudoku = input.substring(4);
        Logger.debug("Formatter: Sudoku has been formatted to: " + this.sudoku);
        Logger.debug("");
    }

    public String getNumber() {
        Logger.debug("------ Formatter: getNumber() ------");
        return this.number;
    }

    public String getSudoku() {
        Logger.debug("------ Formatter: getSudoku() ------");
        return this.sudoku;
    }
}