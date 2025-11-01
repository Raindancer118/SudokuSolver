package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Implementiert die Sudoku-Regel Hidden Triple.
 *
 * <p>Ein Hidden Triple tritt auf, wenn genau drei Kandidaten in genau drei Feldern
 * innerhalb einer Zeile, Spalte oder eines 3x3-Blocks vorkommen. Alle anderen Kandidaten
 * in diesen Feldern werden entfernt.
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
 *  * ist in einer eigenen Klasse gekapselt) und wurde im Rahmen des Test-First-Ansatzes entwickelt.
 *  * Alle zugehörigen Unit-Tests befinden sich in {@code HiddenTripleRuleTest}.
 */

public class HiddenTripleRule implements IRule {

    /**
     * Wendet die Hidden-Triple-Regel auf das übergebene Sudoku-Grid an.
     *
     * <p>Es werden alle neun Zeilen, Spalten und Boxen überprüft.
     * Sobald ein Hidden Triple identifiziert wird, werden alle anderen Kandidaten
     * aus den Feldern des Triples entfernt und die Regel dann beendet.
     *
     * @param grid das Sudoku-Gitter, auf das die Regel angewendet wird
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return die Gesamtzahl der erfolgreichen Kandidaten-Entfernungen
     */
    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ HiddenTripleRule: apply() ------");
        Logger.methodCall("------ HiddenTripleRule: apply() ------");
        int totalChangesMade = 0; //Zähler der Änderungen.

        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenTripleAndIsolateInGroup(grid.getRow(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }
        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenTripleAndIsolateInGroup(grid.getColumn(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }
        // Blöcke prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findHiddenTripleAndIsolateInGroup(grid.getNineBox(blockIndex), counter);
                // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
                if(totalChangesMade > 0) {
                    return totalChangesMade;
                }
            }
        }

        // Regel beenden bei nicht erfolgreicher Prüfung
        return totalChangesMade;
    }

    private int findHiddenTripleAndIsolateInGroup(Field[] group, Stats counter) {
        Logger.methodCall("------ HiddenTripleRule: findHiddenTripleAndIsolateInGroup() ------");

        /**
         * Prüft eine einzelne Gruppe auf Hidden Triples und entfernt andere Kandidaten.
         *
         * @param group Array von 9 Feldern (Zeile, Spalte oder Block)
         * @param counter Das Zählobjekt für die Regelanwendungen
         * @return Anzahl der erfolgreich entfernten Kandidaten
         */
        int changesInGroup = 0; // Zähler der Änderungen in der Gruppe
        int applied = 0; // Zähler der Regelanwendungen

        // Alle möglichen Kandidatentriple durchlaufen (1–9)
        for (int candidate1 = 1; candidate1 <= 7; candidate1++) {
            for (int candidate2 = candidate1 + 1; candidate2 <= 8; candidate2++) {
                for (int candidate3 = candidate2 + 1; candidate3 <= 9; candidate3++) {
                    applied++; // Regel anwenden hochzählen

                    // Felder, die die jeweiligen Kandidaten enthalten
                    List<Field> locations1 = new ArrayList<>();
                    List<Field> locations2 = new ArrayList<>();
                    List<Field> locations3 = new ArrayList<>();

                    // Alle Felder der Gruppe prüfen, ob sie die Kandidaten enthalten und Felder speichern
                    for (Field field : group) {
                        if (field != null && field.getValue() == 0) {
                            List<Integer> candidates = field.showCandidates();
                            if (candidates.contains(candidate1)) {
                                locations1.add(field);
                            }
                            if (candidates.contains(candidate2)) {
                                locations2.add(field);
                            }
                            if (candidates.contains(candidate3)) {
                                locations3.add(field);
                            }
                        }
                    }

                    // Prüfen, ob die drei Kandidaten genau in denselben drei Feldern vorkommen
                    if (locations1.size() == 3 && new HashSet<>(locations1).equals(new HashSet<>(locations2)) && new HashSet<>(locations1).equals(new HashSet<>(locations3))) {
                        Field field1 = locations1.get(0);
                        Field field2 = locations1.get(1);
                        Field field3 = locations1.get(2);

                        // Entfernen von Kandidaten, die nicht Teil des Hidden Triples sind aus field1
                        List<Integer> candidatesIn1 = new ArrayList<>(field1.showCandidates());
                        for (int candi : candidatesIn1) {
                            if (candi != candidate1 && candi != candidate2 && candi != candidate3) {
                                if (field1.removeCandidate(candi)) {
                                    changesInGroup++;
                                }
                            }
                        }
                        // Entfernen von Kandidaten, die nicht Teil des Hidden Triples sind aus field2
                        List<Integer> candidatesIn2 = new ArrayList<>(field2.showCandidates());
                        for (int candi : candidatesIn2) {
                            if (candi != candidate1 && candi != candidate2 && candi != candidate3) {
                                if (field2.removeCandidate(candi)) {
                                    changesInGroup++;
                                }
                            }
                        }
                        // Entfernen von Kandidaten, die nicht Teil des Hidden Triples sind aus field3
                        List<Integer> candidatesIn3 = new ArrayList<>(field3.showCandidates());
                        for (int candi : candidatesIn3) {
                            if (candi != candidate1 && candi != candidate2 && candi != candidate3) {
                                if (field3.removeCandidate(candi)) {
                                    changesInGroup++;
                                }
                            }
                        }
                        // Methode beenden bei erfolgreicher Prüfung und Entfernung von Kandidaten
                        if(changesInGroup > 0){
                            counter.addRuleCount(applied);
                            return changesInGroup;
                        }
                    }
                }
            }
        }
        // Regelanwendungen addieren und Menge der entfernten Kandidaten zurückgeben bei nicht erfolgreicher Prüfung
        counter.addRuleCount(applied);
        return changesInGroup;
    }
}
