package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.*;

/**
 * Implementierung der Sudoku-Strategie Hidden Single.
 *
 * <p>Ein "Hidden Single" ist ein Kandidat, der in einer Zeile, Spalte oder Box
 * nur in einem Feld vorkommt. In diesem Fall kann dieses Feld auf diesen Wert
 * reduziert werden und alle anderen Kandidaten werden entfernt.
 *
 * <p>Die Klasse wird über das {@link IRule}-Interface vom Regel-Controller {@code RulesLawyer}
 * aufgerufen und arbeitet direkt auf dem {@link Grid} und dessen {@link Field}-Objekten.
 * Über das übergebene {@link Stats}-Objekt wird die Anzahl der Regelanwendungen an das Statistikmodul
 * weitergegeben. Der {@link Logger} dokumentiert alle Regel- und Methodenaufrufe,
 * um den Lösungsprozess nachvollziehbar zu machen.
 *
 * <p>Nach der ersten erfolgreichen Anwendung wird die Regel abgebrochen,
 * sodass das Regelwerk erneut von oben beginnt. Dies sorgt dafür,
 * dass das Gitter konsistent bleibt, bevor komplexere Regeln aktiv werden.
 *
 * <p>Die Implementierung folgt dem Prinzip der Single Responsibility (jede Regel
 * ist in einer eigenen Klasse gekapselt) und wurde im Rahmen des Test-First-Ansatzes entwickelt.
 * Alle zugehörigen Unit-Tests befinden sich in {@code HiddenSingleRuleTest}.
 */

public class HiddenSingleRule implements IRule {

    /**
     * Wendet die Hidden Single Regel auf das gesamte Grid an.
     *
     * <p>Es werden alle neun Zeilen, Spalten und Boxen überprüft.
     * Sobald ein Naked Triple identifiziert wird, werden dessen Kandidaten
     * aus allen anderen Feldern der entsprechenden Gruppe entfernt und die Regel beendet.
     *
     * @param grid Das Sudoku-Grid, auf dem die Regel angewendet wird
     * @param counter Das Zählobjekt für die Regelanwendungen
     * @return Die Gesamtzahl der erfolgreich entfernten Kandidaten
     */
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ HiddenSingleRule: apply() ------");
        Logger.methodCall("------ HiddenSingleRule: apply() ------");
        int totalChangesMade = 0; //Zähler der Änderungen.

        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenSingleAndIsolateInGroup(grid.getRow(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }
        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenSingleAndIsolateInGroup(grid.getColumn(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }
        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findHiddenSingleAndIsolateInGroup(grid.getNineBox(blockIndex), counter);
                // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
                if(totalChangesMade > 0) {
                    return totalChangesMade;
                }
            }
        }

        // Regel beenden bei nicht erfolgreicher Prüfung
        return totalChangesMade;
    }

    private int findHiddenSingleAndIsolateInGroup(Field[] group, Stats counter) {
        Logger.methodCall("------ HiddenSingleRule: findHiddenSingleAndIsolateInGroup() ------");

        /**
         * Prüft ein Array von Feldern (Gruppe: Zeile, Spalte oder Block) auf Hidden Singles.
         *
         * Wenn ein Kandidat nur in einem Feld der Gruppe vorkommt,
         * werden alle anderen Kandidaten aus diesem Feld entfernt.
         *
         * @param group Array von Feldern, die überprüft werden sollen
         * @param counter Das Zählobjekt für die Regelanwendungen
         * @return Anzahl der erfolgreich entfernten Kandidaten
         */
        int changesInGroup = 0; // Zähler der Änderungen in der Gruppe
        int applied = 0; // Zähler der Regelanwendungen

        // Prüfe jeden Kandidaten von 1 bis 9
        for (int candidate = 1; candidate <= 9; candidate++) {
            applied++; // Regel anwenden hochzählen
            Field targetField = null;
            int occurs = 0;

            // Finde, in wie vielen Feldern der Kandidat vorkommt
            for (Field field : group) {
                if (field.getValue() == 0 && field.showCandidates().contains(candidate)) {
                    occurs++;
                    targetField = field;
                }
                // Bei mehr als einem Feld, Regel abbrechen
                if (occurs > 1) break;
            }

            // Kandidat kommt nur einmal vor, dann Hidden Single
            if (occurs == 1 && targetField != null) {
                Set<Integer> candidatesToRemove = new HashSet<>(targetField.showCandidates());
                candidatesToRemove.remove(candidate);

                // Entferne alle anderen Kandidaten
                for (int valueToRemove : candidatesToRemove) {
                    if (targetField.removeCandidate(valueToRemove)) {
                        changesInGroup++;
                    }
                }
                // Regel beenden bei erfolgreicher Prüfung und Entfernung von Kandidaten
                if(changesInGroup > 0){
                    counter.addRuleCount(applied);
                    return changesInGroup;
                }
            }
        }
        // Regelanwendungen addieren und Menge der entfernten Kandidaten zurückgeben bei nicht erfolgreicher Prüfung
        counter.addRuleCount(applied);
        return changesInGroup;
    }
}
