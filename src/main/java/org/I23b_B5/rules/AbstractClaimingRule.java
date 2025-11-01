package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.I23b_B5.model.Stats;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstrakte Klasse für Claiming Rules
 * Diese Klasse implementiert IRule und stellt allgemeine Hilfsmethoden bereit,
 * die für die Implementierung von Anspruchsregeln erforderlich sind.
 */
public abstract class AbstractClaimingRule implements IRule {

    /**
     * Die konkrete Implementierung (für Pairs oder Triples)
     * muss die eigentliche Regelanwendungslogik bereitstellen.
     *
     * @param grid Das Sudoku-Raster, auf das die Regel angewendet wird.
     * @param counter Das Statistikobjekt zum Nachverfolgen von Regelanwendungen.
     * @return Die Gesamtzahl der am Raster vorgenommenen Änderungen.
     */
    @Override
    public abstract int apply(Grid grid, Stats counter);

    /**
     * Findet alle ungelösten Felder innerhalb einer bestimmten Gruppe (Zeile, Spalte oder Kasten),
     * die einen bestimmten Kandidaten enthalten.
     * <p>
     * Diese Methode ist {@code protected}, damit sie von abgeleiteten Klassen verwendet werden kann.
     *
     * @param group Ein Array von {@code Field}-Objekten, die die zu durchsuchende Gruppe darstellen.
     * @param candidate Die zu suchende Kandidatennummer.
     * @return Eine {@code Liste} von {@code Feld} Objekten, die den angegebenen Kandidaten enthalten.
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
     Entfernt einen bestimmten Kandidaten aus allen Feldern innerhalb eines Kastens,
     **except** der Felder, die in der angegebenen „Anspruchs“-Zeile oder -Spalte liegen.
     * <p>
     * Diese Methode ist {@code protected}, damit sie von abgeleiteten Klassen verwendet werden kann.
     *
     * @param boxFields Ein Array von {@code Field}-Objekten, die die Box darstellen.
     * @param candidate Die Nummer des Kandidaten, der ausscheidet.
     * @param claimingRow Der Zeilenindex, der übersprungen werden muss (-1, wenn keine Zeile beansprucht wird).
     * @param claimingCol Der Spaltenindex, der übersprungen werden muss (-1, wenn keine Spalte beansprucht wird).
     * @return Die Gesamtzahl der Änderungen (Eliminierungen), die an der Box vorgenommen wurden.
     */
    protected int removeCandidateFromBox(Field[] boxFields, int candidate, int claimingRow, int claimingCol) {
        Logger.methodCall("------ AbstractClaimingRule: removeCandidateFromBox() ------");
        int changesMade = 0;

        // Null-check für das input array
        if (boxFields == null) {
            return 0;
        }

        for (Field field : boxFields) {
            if (field == null) {
                continue;
            }
            // Bestimmt, ob das Feld übersprungen werden soll, weil es Teil der Anspruchszeile ist.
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

