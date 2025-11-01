package org.I23b_B5.rules;


import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Field;


import java.util.ArrayList;
import java.util.List;

/**
 * Implementiert die Sudoku-Regel Naked Pair.
 *
 * <p>Diese Regel basiert auf der Beobachtung, dass zwei Felder innerhalb einer Gruppe
 * (Zeile, Spalte oder Box) exakt dasselbe Paar von Kandidaten enthalten können.
 * In diesem Fall müssen diese beiden Kandidaten auf diese beiden Felder verteilt werden
 * und können somit aus allen anderen Feldern der Gruppe entfernt werden.
 *
 * <p>Die Klasse wird über das {@link IRule}-Interface vom Regel-Controller {@code RulesLawyer}
 * aufgerufen und arbeitet direkt auf dem {@link Grid} und dessen {@link Field}-Objekten.
 * über das übergebene {@link Stats}-Objekt wird die Anzahl der Regelanwendungen an das Statistikmodul
 * weitergegeben. Der {@link Logger} dokumentiert alle Regel- und Methodenaufrufe,
 * um den Lösungsprozess nachvollziehbar zu machen.
 *
 * <p>Nach der ersten erfolgreichen Anwendung wird die Regel abgebrochen,
 * sodass das Regelwerk erneut von oben beginnt. Dies sorgt dafür,
 * dass das Gitter konsistent bleibt, bevor komplexere Regeln aktiv werden.
 *
 * <p>Die Implementierung folgt dem Prinzip der Single Responsibility (jede Regel
 * ist in einer eigenen Klasse gekapselt) und wurde im Rahmen des Test-First-Ansatzes entwickelt.
 * Alle zugehörigen Unit-Tests befinden sich in {@code TwinPairRuleTest}.
 */

public class TwinPairRule implements IRule {

    /**
     * Wendet die Twin-Pair-Regel auf das übergebene Sudoku-Grid an.
     *
     * <p>Es werden alle neun Zeilen, Spalten und Boxen überprüft.
     * Sobald ein Twin Pair identifiziert wird, werden diese beiden Kandidaten
     * aus allen anderen Feldern der entsprechenden Gruppe entfernt und die Regel gestoppt.
     *
     * @param grid das Sudoku-Gitter, auf das die Regel angewendet wird
     * @param counter das Zählobjekt für die Regelanwendungen
     * @return die Gesamtzahl der erfolgreichen Kandidaten-Entfernungen
     */

    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ TwinPairRule: apply() ------");
        Logger.methodCall("------ TwinPairRule: apply() ------");
        int totalChangesMade = 0; // Zähler für die Gesamtzahl der Änderungen

        // Prüfe alle 9 Zeilen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findTwinPairsInGroup(grid.getRow(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }

        // Prüfe alle 9 Spalten
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findTwinPairsInGroup(grid.getColumn(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }

        // Prüfe alle 9 Blöcke
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findTwinPairsInGroup(grid.getNineBox(blockIndex), counter);
                // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
                if(totalChangesMade > 0) {
                    return totalChangesMade;
                }
            }
        }

        return totalChangesMade; // Gib die Gesamtzahl der Änderungen zurück
    }

    private int findTwinPairsInGroup(Field[] group, Stats counter) {
        Logger.methodCall("------ TwinPairRule: findTwinPairsInGroup() ------");

        /**
         * Sucht innerhalb einer gegebenen Gruppe (Zeile, Spalte oder Box)
         * nach Twin Pairs und entfernt deren Kandidaten aus den übrigen Feldern.
         *
         * @param group die Felder einer Sudoku-Gruppe
         * @param stats das Zählobjekt für die Regelanwendungen
         * @return die Anzahl der vorgenommenen Änderungen, also der entfernten Kandidaten
         */
        int changesInGroup = 0; // Zähler für Änderungen innerhalb dieser Gruppe
        int applied = 0; // Zähler für die Regelanwendungen

        List<Field> potentialPairFields = new ArrayList<>(); // Liste für Felder, die potenziell ein Paar bilden könnten

        // Identifiziere alle Felder in der Gruppe, die genau zwei Kandidaten haben.
        for (Field field : group) {
            // Berücksichtige nur Felder, die noch nicht gelöst sind
            if (field != null && field.showCandidates().size() == 2) {
                potentialPairFields.add(field);
            }
        }

        // Wenn es weniger als zwei potenzielle Felder gibt, kann kein Paar existieren.
        if (potentialPairFields.size() < 2) {
            counter.addRuleCount(0);
            return 0; // Keine Änderungen in dieser Gruppe möglich
        }

        // Vergleiche die potenziellen Felder paarweise, um ein echtes Twin Pair zu finden.
        for (int i = 0; i < potentialPairFields.size(); i++) {
            for (int j = i + 1; j < potentialPairFields.size(); j++) {
                applied++;

                Field field1 = potentialPairFields.get(i);
                Field field2 = potentialPairFields.get(j);

                List<Integer> candidates1 = field1.showCandidates();
                List<Integer> candidates2 = field2.showCandidates();

                // Prüfe, ob beide Felder exakt das gleiche Set von zwei Kandidaten haben.
                if (candidates1.equals(candidates2)) {
                    // Ein Twin Pair gefunden.
                    List<Integer> pairValues = candidates1;

                    // Eliminieren der Kandidaten des Paares aus allen anderen Feldern in der Gruppe.
                    for (Field fieldToClean : group) {
                        // Die Felder des Paares selbst dürfen nicht verändert werden.
                        if (fieldToClean != null && fieldToClean != field1 && fieldToClean != field2) {
                            // Versuchen, beide Kandidaten des Paares aus diesem anderen Feld zu entfernen.
                            for (int valueToRemove : pairValues) {
                                if (fieldToClean.removeCandidate(valueToRemove)) {
                                    changesInGroup++; // Erhöhe den Zähler nur, wenn das Entfernen erfolgreich war.
                                }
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