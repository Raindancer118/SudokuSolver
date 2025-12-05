package org.I23b_B5.solver;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Die Klasse `RulesLawyer` implementiert die Logik zur Lösung eines Sudoku-Rätsels
 * unter Anwendung einer Liste von Regeln. Sie verwaltet den Zustand des Gitters,
 * zeichnet Statistiken auf und überprüft, ob das Sudoku gelöst ist.
 */
public class RulesLawyer {

    private final ArrayList<IRule> rules; // Liste der anzuwendenden Regeln
    private final Grid grid; // Das Sudoku-Gitter
    private final Stats stats; // Statistiken zur Lösung

    /**
     * Konstruktor für die Klasse `RulesLawyer`.
     *
     * @param rules Die Liste der Regeln, die auf das Sudoku angewendet werden sollen.
     * @param grid  Das Sudoku-Gitter, das gelöst werden soll.
     * @param stats Ein Objekt zur Aufzeichnung von Statistiken.
     */
    public RulesLawyer(ArrayList<IRule> rules, Grid grid, Stats stats) {
        Logger.methodCall("------ RulesLawyer-Constructor (ArrayList<IRule> rules, Grid grid, Stats stats) ------");
        this.rules = rules;
        this.grid = grid;
        this.stats = stats;
    }

    /**
     * Führt den Lösungsprozess für das Sudoku aus. Wendet die Regeln iterativ an,
     * bis das Sudoku gelöst, fehlerhaft oder keine weiteren Änderungen möglich sind.
     */
    public void solve() {
        Logger.methodCall("------ RulesLawyer: solve() ------");
        final int MAX_RUNS = 100; // Sicherheitsnetz für maximale Durchläufe
        int runs = 0;

        if (grid == null || Objects.equals(grid.getStatus(), "fehlerhaft")) {
            stats.recordStatus("fehlerhaft");
            return;
        }

        while (runs < MAX_RUNS) {
            runs++;

            if (checkSolved() == 1) {
                Logger.debug("RulesLawyer: Grid is already solved at the start of a new pass. Stopping early.");
                grid.setStatus(1);
                stats.recordStatus("gelöst");
                stats.saveSudoku(grid.toString());
                Logger.printGrid(grid.toString().substring(4,85));
                return;
            }

            boolean changeMadeInThisPass = false;

            for (IRule rule : rules) {
                int changes = rule.apply(grid, stats);

                if (changes > 0) {
                    Logger.debug("RulesLawyer: Rule '" + rule.getClass().getSimpleName() + "' made " + changes + " changes.");
                    Logger.debug("Grid state after " + rule.getClass().getSimpleName() + ": " + grid);
                    changeMadeInThisPass = true;
                    break;
                }
            }

            if (!changeMadeInThisPass) {
                if (checkSolved() == 1) {
                    Logger.debug("RulesLawyer: Sudoku is solved.");
                    grid.setStatus(1);
                    stats.recordStatus("gelöst");
                } else if (checkSolved() == 2) {
                    Logger.debug("RulesLawyer: Sudoku became invalid. Aborting.");
                    grid.setStatus(2);
                    stats.recordStatus("fehlerhaft");
                } else {
                    Logger.debug("RulesLawyer: No further changes possible, puzzle unsolved.");
                    grid.setStatus(0);
                    stats.recordStatus("nicht gelöst");
                }
                stats.saveSudoku(grid.toString());
                Logger.printGrid(grid.toString().substring(4));
                return;
            }
        }
    }

    /**
     * Überprüft, ob das Sudoku gelöst, fehlerhaft oder unvollständig ist.
     *
     * @return 1, wenn das Sudoku gelöst ist; 2, wenn es fehlerhaft ist;
     *         0, wenn es unvollständig ist.
     */
    public int checkSolved() {
        Logger.methodCall("------ RulesLawyer: checkSolved() ------");

        boolean hasEmpty = false;

        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];

            Field[] row = grid.getRow(i);
            if (row != null) {
                for (Field f : row) {
                    if (f == null) continue;
                    int v = f.getValue();
                    if (v == 0) {
                        hasEmpty = true;
                        continue;
                    }
                    if (v < 0 || v > 9) {
                        Logger.debug("Invalid value detected in row " + i + ": " + v);
                        return 2;
                    }
                    if (rowSeen[v]) {
                        Logger.debug("Duplicate detected in row " + i + ": " + v);
                        return 2;
                    }
                    rowSeen[v] = true;
                }
            }

            Field[] col = grid.getColumn(i);
            if (col != null) {
                for (Field f : col) {
                    if (f == null) continue;
                    int v = f.getValue();
                    if (v == 0) {
                        hasEmpty = true;
                        continue;
                    }
                    if (v < 0 || v > 9) {
                        Logger.debug("Invalid value detected in column " + i + ": " + v);
                        return 2;
                    }
                    if (colSeen[v]) {
                        Logger.debug("Duplicate detected in column " + i + ": " + v);
                        return 2;
                    }
                    colSeen[v] = true;
                }
            }
        }

        for (int box = 0; box < 9; box++) {
            boolean[] seen = new boolean[10];
            Field[] nine = grid.getNineBox(box);
            if (nine == null) continue;

            for (Field f : nine) {
                if (f == null) continue;
                int v = f.getValue();
                if (v == 0) {
                    hasEmpty = true;
                    continue;
                }
                if (v < 0 || v > 9) {
                    Logger.debug("Invalid value detected in box " + box + ": " + v);
                    return 2;
                }
                if (seen[v]) {
                    Logger.debug("Duplicate detected in box " + box + ": " + v);
                    return 2;
                }
                seen[v] = true;
            }
        }

        if (hasEmpty) {
            Logger.debug("Grid not yet solved, empty fields exist.");
            return 0;
        } else {
            Logger.debug("Grid fully solved, no conflicts found.");
            return 1;
        }
    }

    /**
     * Gibt die Liste der Regeln zurück, die auf das Sudoku angewendet werden.
     *
     * @return Die Liste der Regeln.
     */
    public ArrayList<IRule> getRules() {
        return this.rules;
    }
}
