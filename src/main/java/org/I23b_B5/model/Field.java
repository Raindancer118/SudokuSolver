package org.I23b_B5.model;

import org.I23b_B5.cli.Logger;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Die Klasse Field.
 * Wird für die Felder des Sudoku-Rasters verwendet.
 * @author Tobias Pusch
 */
public class Field {
    /**
     * Die Zeile.
     */
    private int row;
    /**
     * Die Spalte.
     */
    private int column;
    /**
     * Der Wert.
     */
    private int value;
    /**
     * Speichert eine Liste möglicher ganzzahliger werte, die dieses Feld haben könnte.
     * Enthält immer mindestens einen wert (den aktuellen Wert, wenn gesetzt).
     */
    private ArrayList<Integer> candidates;

    /**
     * Erstellt ein neues Feld (Konstruktor).
     * wenn der Wert 0 ist, sind alle Zahlen von 1 bis 9 mögliche Kandidaten.
     *
     * @param row    die Zeile
     * @param column die Spalte
     * @param value  der Wert
     */
    public Field(int row, int column, int value) {
        Logger.methodCall("------ Field-Constructor (Row: " + row + ", Column: " + column + ", Value: " + value + " ------");
        this.row = row;
        this.column = column;
        this.value = value;

        if (value == 0) {
            // Wenn der Wert 0 ist, sind alle Zahlen von 1 bis 9 mögliche Kandidaten.
            candidates = new ArrayList<Integer>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9));
        } else {
            // Wenn das Feld bereits einen Wert hat, ist dieser der einzige Kandidat.
            candidates = new ArrayList<Integer>(Arrays.asList(value));
        }

    }

    /**
     * Gibt eine Zeile zurück.
     *
     * @return die Zeilennummer
     */
    public int getRow() {
        Logger.frequentMethodCall("------ Field: getRow() ------");
        return row;
    }

    /**
     * Gibt die Spalte zurück.
     *
     * @return die Spaltennummer
     */
    public int getColumn() {
        Logger.frequentMethodCall("------ Field: getColumn() ------");
        return column;

    }

    /**
     * Gibt den Wert des Feldes zurück.
     *
     * @return der aktuelle Wert
     */
    public int getValue() {
        Logger.frequentMethodCall("------ Field: getValue() ------");
        return value;

    }

    /**
     * Gibt eine unveränderliche Ansicht der Kandidaten zurück.
     * Zur veränderung der Kandidatenliste sollten die RemoveCandidate-Methode verwendet werden.
     * @return die Liste der Kandidaten
     */
    public List<Integer> showCandidates() {
        Logger.frequentMethodCall("------ Field: showCandidates() ------");
        List<Integer> ReadOnlyCandidates = Collections.unmodifiableList(candidates);
        return ReadOnlyCandidates;

    }

    /**
     * Entfernt einen Kandidaten aus der Kandidatenliste.
     * Wenn danach nur noch ein Kandidat übrig bleibt, wird dieser als Wert gesetzt.
     *
     * @param candidate der zu entfernende Kandidat
     * @return true, wenn der Kandidat erfolgreich entfernt wurde,
     *         false, wenn der Kandidat nicht vorhanden war oder bereits der Wert ist
     */
    public boolean removeCandidate(int candidate) {
        Logger.frequentMethodCall("------ Field: removeCandidate(Candidate: " + candidate + ") ------");
        if (candidates.contains(candidate) && candidate != value) {
            candidates.remove(Integer.valueOf(candidate));
            if (candidates.size() == 1) {
                this.value = candidates.get(0);
            }
            return true;
        } else {
            return false;
        }

    }

}
