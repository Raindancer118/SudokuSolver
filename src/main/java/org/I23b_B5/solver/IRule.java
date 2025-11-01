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
 * <p>Eine Regel durchsucht dabei das {@link Grid}-Objekt nach Mustern oder speziellen Situationen
 * und führt Änderungen an der Liste der Kandidaten der {@link org.I23b_B5.model.Field}-Objekte durch,
 * indem sie ausgeschlossene Kandidaten entfernt.
 *
 * <p>Die Klasse wird über das {@link IRule}-Interface vom Regel-Controller {@code RulesLawyer}
 * aufgerufen und arbeitet direkt auf dem {@link Grid} und dessen {@link org.I23b_B5.model.Field}-Objekten.
 * Über das übergebene {@link Stats}-Objekt wird die Anzahl der Regelanwendungen an das Statistikmodul
 * weitergegeben. Der {@link org.I23b_B5.cli.Logger} dokumentiert alle Regel- und Methodenaufrufe,
 * um den Lösungsprozess nachvollziehbar zu machen.
 *
 * <p>Das Interface folgt dem Prinzip der Abstraktion, da es nur vorgibt,
 * dass eine Regel angewendet werden kann, aber nicht wie genau sie das tut.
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
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return die Anzahl der vorgenommenen Änderungen
     */
    int apply (Grid grid, Stats counter);
}
