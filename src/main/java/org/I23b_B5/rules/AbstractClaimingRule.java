package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstrakte Basisklasse für Claiming-Regeln (Pair, Triple, etc.).
 * Implementiert IRule und stellt gemeinsame Hilfsmethoden bereit.
 */
public abstract class AbstractClaimingRule implements IRule {

    /**
     * Die konkrete Implementierung (für Pairs oder Triples)
     * muss diese Methode bereitstellen.
     */
    @Override
    public abstract int apply(Grid grid, Stats counter);

    /**
     * Findet alle Felder in einer gegebenen Gruppe (Zeile/Spalte),
     * die einen bestimmten Kandidaten haben und noch nicht gelöst sind.
     * (protected, damit erbende Klassen sie nutzen können)
     */
    protected List<Field> findFieldsWithCandidate(Field[] group, int candidate) {
        Logger.methodCall("------ AbstractClaimingRule: findFieldsWithCandidate() ------");
        List<Field> foundFields = new ArrayList<>();

        if (group == null) {
            return foundFields;
        }

        for (Field field : group) {
            if (field != null && field.getValue() == 0) {
                List<Integer> candidates = field.showCandidates();
                if (candidates != null && candidates.contains(candidate)) {
                    foundFields.add(field);
                }
            }
        }
        return foundFields;
    }

    /**
     * Entfernt einen Kandidaten aus allen Feldern einer Box,
     * außer denen, die in der 'claiming' Zeile oder Spalte liegen.
     * (protected, damit erbende Klassen sie nutzen können)
     */
    protected int removeCandidateFromBox(Field[] boxFields, int candidate, int claimingRow, int claimingCol) {
        Logger.methodCall("------ AbstractClaimingRule: removeCandidateFromBox() ------");
        int changesMade = 0;

        // Null-Check
        if (boxFields == null) {
            return 0;
        }

        for (Field field : boxFields) {
            if (field == null) {
                continue;
            }

            boolean skip = (claimingRow != -1 && field.getRow() == claimingRow) ||
                    (claimingCol != -1 && field.getColumn() == claimingCol);

            if (!skip && field.getValue() == 0) {
                List<Integer> currentCandidates = field.showCandidates();
                if (currentCandidates != null && currentCandidates.contains(candidate)) {
                    if (field.removeCandidate(candidate)) {
                        Logger.debug("AbstractClaimingRule: Removed candidate " + candidate + " from Field(" +
                                field.getRow() + "," + field.getColumn() + ") in box.");
                        changesMade++;
                    }
                }
            }
        }
        return changesMade;
    }

}

