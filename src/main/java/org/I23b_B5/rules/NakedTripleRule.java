package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Field;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementiert die Sudoku-Regel Naked Triple.
 *
 * <p>Diese Regel basiert darauf, dass drei Felder innerhalb einer Gruppe (Zeile, Spalte oder Box)
 * genau drei gemeinsame Kandidaten enthalten. Diese drei Kandidaten können dann aus allen anderen Feldern
 * der Gruppe entfernt werden, da sie sicher in diesen drei Feldern vorkommen müssen.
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
 * Alle zugehörigen Unit-Tests befinden sich in {@code NakedTripleRuleTest}.
 */

public class NakedTripleRule implements IRule {

    /**
     * Wendet die Naked-Triple-Regel auf das übergebene Sudoku-Grid an.
     *
     * <p>Es werden alle neun Zeilen, Spalten und Boxen überprüft.
     * Sobald ein Naked Triple identifiziert wird, werden dessen Kandidaten
     * aus allen anderen Feldern der entsprechenden Gruppe entfernt.
     * Dann wird die Regel sofort beendet.
     *
     * @param grid das Sudoku-Gitter, auf das die Regel angewendet wird
     * @param counter Das Zählobjekt für die Regelanwendungen
     * @return die Gesamtzahl der erfolgreichen Kandidaten-Entfernungen
     */

    @Override
    public int apply(Grid grid, Stats counter) {
        Logger.ruleCall("------ NakedTripleRule: apply() ------");
        Logger.methodCall("------ NakedTripleRule: apply() ------");
        int totalChangesMade = 0; // Zähler für die Gesamtzahl der Änderungen

        // Prüfe alle 9 Zeilen
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findNakedTriplesInGroup(grid.getRow(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }

        // Prüfe alle 9 Spalten
        for (int i = 0; i < 9; i++) {
            totalChangesMade += findNakedTriplesInGroup(grid.getColumn(i), counter);
            // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
            if(totalChangesMade > 0) {
                return totalChangesMade;
            }
        }

        // Prüfe alle 9 Blöcke
        for (int row = 0; row < 9; row += 3) {
            for (int col = 0; col < 9; col += 3) {
                int blockIndex = grid.calculateBox(row, col);
                totalChangesMade += findNakedTriplesInGroup(grid.getNineBox(blockIndex), counter);
                // Regel nach dem ersten erfolgreichen Prüfen und entfernen beenden
                if(totalChangesMade > 0) {
                    return totalChangesMade;
                }
            }
        }

        // Regel beenden bei nicht erfolgreicher Prüfung
        counter.addRuleCount(0);
        return totalChangesMade;
    }

    private int findNakedTriplesInGroup(Field[] group, Stats counter) {
        Logger.methodCall("------ NakedTripleRule: findNakedTriplesInGroup() ------");


        /**
         * Sucht innerhalb einer gegebenen Gruppe (Zeile, Spalte oder Box)
         * nach Naked Triples und entfernt deren Kandidaten aus den übrigen Feldern.
         *
         * @param group die Felder einer Sudoku-Gruppe
         * @param counter Das Zählobjekt für die Regelanwendungen
         * @return die Anzahl der vorgenommenen Änderungen, also der entfernten Kandidaten
         */

        int changesInGroup = 0; // Zähler für Änderungen innerhalb dieser Gruppe
        int applied = 0; // Zähler für die Regelanwendungen

        List<Field> potentialTripleFields = new ArrayList<>(); // Liste für Felder, die potenziell ein Triple bilden könnten.

        // Identifiziere alle Felder in der Gruppe, die genau zwei Kandidaten haben.
        for (Field field : group) {
            // Berücksichtige nur Felder, die noch nicht gelöst sind.
            if (field != null && field.getValue() == 0) {
                int size = field.showCandidates().size();
                if (size == 2 || size == 3) {
                    potentialTripleFields.add(field);
                }
            }
        }

        // Wenn es weniger als zwei potenzielle Felder gibt, kann kein Paar existieren.
        if (potentialTripleFields.size() < 3) {
            return 0; // Keine Änderungen in dieser Gruppe möglich.
        }

        // Vergleiche alle Kombinationen von drei Feldern aus der Liste.
        for (int i = 0; i < potentialTripleFields.size(); i++) {
            for (int j = i + 1; j < potentialTripleFields.size(); j++) {
                for (int k = j + 1; k < potentialTripleFields.size(); k++) {
                    applied++; // Regel anwenden hochzählen
                    Field field1 = potentialTripleFields.get(i);
                    Field field2 = potentialTripleFields.get(j);
                    Field field3 = potentialTripleFields.get(k);

                    // Finde die Vereinigungsmenge der Kandidaten dieser drei Felder.
                    Set<Integer> unionCandidates = new HashSet<>(field1.showCandidates());
                    unionCandidates.addAll(field2.showCandidates());
                    unionCandidates.addAll(field3.showCandidates());

                    // Prüfe, ob die Vereinigungsmenge exakt drei Kandidaten hat.
                    if (unionCandidates.size() == 3) {
                        // Ein Naked Triple gefunden.
                        Set<Integer> tripleValues = unionCandidates; // Enthält die drei Kandidaten

                        // Eliminiere die Kandidaten des Triples aus allen anderen Feldern in der Gruppe.
                        for (Field fieldToClean : group) {
                            // Die Felder des Triples selbst dürfen nicht verändert werden.
                            if (fieldToClean != null && fieldToClean != field1 && fieldToClean != field2 && fieldToClean != field3) {
                                // Versuche, die drei Kandidaten des Triples aus diesem anderen Feld zu entfernen.
                                for (int valueToRemove : tripleValues) {
                                    if (fieldToClean.removeCandidate(valueToRemove)) {
                                        changesInGroup++; // Erhöhe den Zähler nur, wenn das Entfernen erfolgreich war.
                                    }
                                }
                            }
                        }
                        // Methode beenden bei erfolgreicher Prüfung und Entfernung von Kandidaten
                        if (changesInGroup > 0) {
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