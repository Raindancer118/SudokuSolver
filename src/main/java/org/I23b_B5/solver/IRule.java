package org.I23b_B5.solver;

import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;

/**
 * Das Interface {@code IRule} beschreibt das Grundverhalten einer Sudoku-Regel.
 *
 * <p>Jede konkrete Regel (z. B. Hidden Single, Naked Pair, Twin Pair usw.)
 * implementiert dieses Interface, um eine bestimmte Logik zur Lösung oder Vereinfachung
 * eines Sudoku Rätsels vorzugeben.
 *
 * <p>Eine Regel durchsucht dabei das Sudoku-Gitter nach Mustern oder speziellen Situationen
 * und führt Änderungen an der Liste der Kandidaten der Felder durch, indem es ausgeschlossene Kandidaten
 * aus der Liste aller in einem Feld möglichen Kandidaten entfernt.
 *
 * <p>Das Interface folgt dem Prinzip der **Abstraktion**, da es nur vorgibt,
 * <em>dass</em> eine Regel angewendet werden kann, aber nicht <em>wie</em> genau sie das tut.
 * So können beliebig viele verschiedene Sudoku-Regeln auf die gleiche Weise eingebunden werden.
 */

public interface IRule {

    /**
     * Wendet die Sudoku-Regel auf das übergebene Sudoku-Gitter an.
     *
     * <p>Die Methode durchsucht das Gitter nach Situationen, auf die die Regel zutrifft,
     * und löscht die entsprechenden Kandidaten.
     *
     * @param grid das Sudoku-Gitter, auf das die Regel angewendet werden soll
     * @return die Anzahl der vorgenommenen Änderungen
     */
    int apply (Grid grid, Stats counter);
}
