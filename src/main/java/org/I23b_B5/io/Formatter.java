package org.I23b_B5.io;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Formatter {
    private String number;
    private String sudoku;
    private IO io; // This warning is not a warning; IntelliJ does not get that this variable can be set via the constructor.

    public Formatter (IO io) {
        Logger.methodCall("------ Formatter-Constructor (IO io) ------");
        this.io = io;
    }

    public Formatter () {
        Logger.methodCall("------ Formatter-Constructor () ------");
        this.io = new IO();
    }

    public void writeOutput (String filename, Stats stats) {
        Logger.methodCall("------ Formatter: writeOutput("+filename+", Grid grid, Stats stats) ------");
        String sudokus = "";
        for (String sudokuString : stats.getSudokus()) {
            Logger.debug("Formatter: Sudoku from stats: " + sudokuString);
            sudokus = sudokus + sudokuString + "\n";
        }
        String solved = stats.getSolvedPuzzles() + " gelöst";
        String notSolved = stats.getNotSolvedPuzzles() + " nicht gelöst";
        String wrong = stats.getFailedPuzzles() + " fehlerhaft";
        int total = stats.getFailedPuzzles() + stats.getNotSolvedPuzzles() + stats.getSolvedPuzzles();
        String rules = stats.getRulesCount() + " Regelanwendungen";
        String output = sudokus + total + " Sudokus\n" + solved + "\n" + notSolved + "\n" + wrong + "\n" + rules;
        Logger.debug("Formatter: Writing the following to file:\n" + output);
        io.writeFile(output, Path.of(filename));
    }

    public List<Grid> getInput (Path path) {
        Logger.methodCall("------ Formatter: getInput(" + path.toString() + ") ------");
        ArrayList<String> input = io.readFile(path);
        List<Grid> returnGrids = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            String line = input.get(i);
            Logger.debug("Formatter: Read line: " + line + " from file.");
            this.number = line.substring(0, 4);
            Logger.debug("Formatter: Number has been formatted to: " + this.number);
            this.sudoku = line.substring(4);
            Logger.debug("Formatter: Sudoku has been formatted to: " + this.sudoku);
            Logger.printGrid(this.sudoku);
            Grid returnGrid = new Grid(this.number, this.sudoku);
            returnGrids.add(returnGrid);
            if (line.length() != 85) {
                Logger.error("Formatter: Input length is incorrect. Expected 85 characters but got " + line.length());
                returnGrid.setStatus(2);
            }
            if (!line.matches("\\d+")) {
                Logger.error("Formatter: Input contains non-digit characters. Sudoku String can only contain digits.");
            }
        }
        Logger.info("Formatter: getInput: Read" + returnGrids.size() + " Sudokus from file.");
        Logger.debug("");
        return returnGrids;
    }

    public String getNumber() {
        Logger.methodCall("------ Formatter: getNumber() ------");
        return this.number;
    }

    public String getSudoku() {
        Logger.methodCall("------ Formatter: getSudoku() ------");
        return this.sudoku;
    }
}