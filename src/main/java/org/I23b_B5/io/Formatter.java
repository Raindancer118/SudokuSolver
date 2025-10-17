package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;

import java.nio.file.Path;

public class Formatter {
    private String number;
    private String sudoku;
    private IO io;

    public Formatter (IO io) {
        this.io = io;
    }

    public Formatter () {
        this.io = new IO();
    }

    public void writeOutput () {

    }

    public void getInput (Path path) {
        String input = io.readFile(path);
        Logger.debug("Read input: " + input + "from file.");
        this.number = input.substring(0, 4);
        Logger.debug("Number has been formatted to: " + this.number);
        this.sudoku = input.substring(4);
        Logger.debug("Sudoku has been formatted to: " + this.sudoku);
    }

    public String getNumber() {
        return this.number;
    }

    public String getSudoku() {
        return this.sudoku;
    }
}
