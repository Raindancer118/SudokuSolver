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
 * Implementiert die Sudoku-Regel Hidden Pair.
 *
 * <p>Ein Hidden Pair tritt auf, wenn zwei Kandidaten
 * in exakt denselben zwei Feldern einer Gruppe (Zeile, Spalte oder Box)
 * vorkommen, aber andere Kandidaten dort ebenfalls noch vorhanden sind.
 * In diesem Fall können alle anderen Kandidaten aus diesen beiden Feldern
 * entfernt werden, da das Paar dort sicher platziert werden muss.
 *
 * <p>Die Klasse wird über das {@link IRule}-Interface vom Regel-Controller {@code RulesLawyer}
 *  * aufgerufen und arbeitet direkt auf dem {@link Grid} und dessen {@link Field}-Objekten.
 *  * Über das übergebene {@link Stats}-Objekt wird die Anzahl der Regelanwendungen an das Statistikmodul
 *  * weitergegeben. Der {@link Logger} dokumentiert alle Regel- und Methodenaufrufe,
 *  * um den Lösungsprozess nachvollziehbar zu machen.
 *
 * <p>Nach der ersten erfolgreichen Anwendung wird die Regel abgebrochen,
 * sodass das Regelwerk erneut von oben beginnt. Dadurch bleibt das Gitter konsistent
 * und Zwischenzustände werden korrekt berücksichtigt, bevor komplexere Regeln aktiv werden.
 *
 * <p>Die Implementierung folgt dem Prinzip der Single Responsibility (jede Regel
 *  * ist in einer eigenen Klasse gekapselt) und wurde im Rahmen des Test-First-Ansatzes entwickelt.
 *  * Alle zugehörigen Unit-Tests befinden sich in {@code HiddenPairRuleTest}.
 */

public class HiddenPairRule implements IRule {

    /**
     * Wendet die Hidden Pair Regel auf das gegebene Sudoku-Grid an.
     *
     * <p>Es werden alle neun Zeilen, Spalten und Boxen überprüft.
     * Sobald ein Hidden Pair identifiziert wird, werden alle anderen Kandidaten
     * aus den Feldern des Pairs entfernt. Nach dem ersten Fund eines Pairs wird abgebrochen,
     * um das Gitter konsistent zu halten und sofort wieder von der ersten Regel der Regelkette zu starten.
     *
     * @param grid das Sudoku-Grid, auf dem die Regel angewendet wird
     * @param counter Das Zählobjekt für die Regelanwendungen
     * @return die Gesamtanzahl der Kandidaten, die erfolgreich entfernt wurden
     */

    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ HiddenPairRule: apply() ------");
        Logger.methodCall("------ HiddenPairRule: apply() ------");
        int totalChangesMade = 0; // Zähler der Änderungen


        // Reihen prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenPairAndIsolateInGroup(grid.getRow(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0){
                return totalChangesMade;
            }
        }
        // Spalten prüfen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findHiddenPairAndIsolateInGroup(grid.getColumn(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0){
                return totalChangesMade;
            }
        }
        // Boxen prüfen
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findHiddenPairAndIsolateInGroup(grid.getNineBox(blockIndex), counter);
                // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
                if(totalChangesMade > 0){
                    return totalChangesMade;
                }
            }
        }
        // Regel beenden bei nicht erfolgreicher Prüfung
        return totalChangesMade;
    }

    private int findHiddenPairAndIsolateInGroup(Field[] group, Stats counter) {
        Logger.methodCall("------ HiddenPairRule: findHiddenPairAndIsolateInGroup() ------");

        /**
         * Durchsucht eine Gruppe (Zeile, Spalte oder Box) nach Hidden Pairs
         * und entfernt überflüssige Kandidaten aus den betroffenen Feldern.
         *
         * <p>Findet die Methode ein gültiges Hidden Pair, werden alle anderen Kandidaten
         * in diesen beiden Feldern gelöscht, die Regelanwendung gezählt und die Methode
         * beendet, um eine sofortige Rückkehr in die Regelkette zu ermöglichen.
         *
         * @param group das zu prüfende Feld-Array
         * @param counter das Zählobjekt für die Regelanwendungen
         * @return die Anzahl der vorgenommenen Änderungen, also der entfernten Kandidaten.
         */

        int changesInGroup = 0; // Zähler der Änderungen in der Gruppe
        int applied = 0; // Zähler der Regelanwendungen

        // Alle möglichen Kandidatenpaare durchlaufen (1–9)
        for (int candidate1 = 1; candidate1 <= 8; candidate1++) {
            for (int candidate2 = candidate1 + 1; candidate2 <= 9; candidate2++) {
                applied++; // Regel anwenden hochzählen

                List<Field> locations1 = new ArrayList<>(); // Felder mit candidate1
                List<Field> locations2 = new ArrayList<>(); // Felder mit candidate2

                // Alle Felder der Gruppe prüfen, ob sie die Kandidaten enthalten
                for (Field field : group) {
                    if (field != null && field.getValue() == 0) {
                        List<Integer> candidates = field.showCandidates();
                        if (candidates.contains(candidate1)) {
                            locations1.add(field);
                        }
                        if (candidates.contains(candidate2)) {
                            locations2.add(field);
                        }
                    }
                }
                // Prüfen, ob die beiden Kandidaten genau in denselben zwei Feldern vorkommen
                if (locations1.size() == 2 && new HashSet<>(locations1).equals(new HashSet<>(locations2))) {
                    Field field1 = locations1.get(0);
                    Field field2 = locations1.get(1);

                    // Überflüssige Kandidaten aus Feld1 entfernen
                    List<Integer> candidatesIn1 = new ArrayList<>(field1.showCandidates());
                    for (int candi : candidatesIn1) {
                        if (candi != candidate1 && candi != candidate2) {
                            if(field1.removeCandidate(candi)){
                                changesInGroup++;
                            }
                        }
                    }

                    // Überflüssige Kandidaten aus Feld2 entfernen
                    List<Integer> candidatesIn2 = new ArrayList<>(field2.showCandidates());
                    for (int candi : candidatesIn2) {
                        if (candi != candidate1 && candi != candidate2) {
                            if(field2.removeCandidate(candi)){
                                changesInGroup++;
                            }
                        }
                    }

                    // Methode beenden bei erfolgreicher Prüfung und Entfernung von Kandidaten
                    if(changesInGroup > 0) {
                        counter.addRuleCount(applied);
                        return changesInGroup;
                    }
                }
            }
        }

        // Regelanwendungen addieren und Menge der entfernten Kandidaten zurückgeben bei nicht erfolgreicher Prüfung
        counter.addRuleCount(applied);
        return changesInGroup;
    }
}
