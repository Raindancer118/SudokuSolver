package org.I23b_B5;

import org.I23b_B5.cli.Interacter;
import org.I23b_B5.cli.Logger;
import org.I23b_B5.io.Formatter;
import org.I23b_B5.model.Stats;
import org.I23b_B5.rules.*;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;

/**
 * Einstiegspunkt der Sudoku-Anwendung.
 *
 * <p>Die {@code App}-Klasse initialisiert alle Sudoku-Regeln, konfiguriert das Logging
 * und startet die interaktive Benutzerschnittstelle.
 *
 * <p>Alle Regeln implementieren das {@link IRule}-Interface, wodurch die
 * Anwendung unabhängig von der konkreten Implementierung der Regel bleibt.
 * Neue Regeln müssen nur hier hinzugefügt werden.
 *
 * <p>Die Reihenfolge der Regeln in der {@link ArrayList} spiegelt nicht deren Wichtigkeit wider,
 * sondern das Logik-Level: Einfachere Regeln, die schneller Lösungen bieten, stehen oben;
 * speziellere Regeln, die erst greifen, wenn die einfacheren nichts mehr finden, stehen unten.
 */

public class App 
{
    public static void main( String[] args )
    {
        setLoggerValues();

        // Initialisierung aller Regeln
        BasicEliminationRule rule1 = new BasicEliminationRule();
        HiddenSingleRule rule2 = new HiddenSingleRule();
        HiddenPairRule rule3 = new HiddenPairRule();
        HiddenTripleRule rule4 = new HiddenTripleRule();
        NakedTripleRule rule5 = new NakedTripleRule();
        TwinPairRule rule6 = new TwinPairRule();
        ClaimingPairRule rule7 = new ClaimingPairRule();
        ClaimingTripleRule rule8 = new ClaimingTripleRule();
        PointingTripleRule rule9 = new PointingTripleRule();
        PointingPairRule rule10 = new PointingPairRule();
        XWingRule rule11 = new XWingRule();

        // ArrayList zum Speichern und Weiterreichen der Regeln
        ArrayList<IRule> rules = new ArrayList<>();

        // Regeln in die Liste einfügen
        rules.add(rule1);
        rules.add(rule2);
        rules.add(rule3);
        rules.add(rule4);
        rules.add(rule5);
        rules.add(rule6);
        rules.add(rule7);
        rules.add(rule8);
        rules.add(rule9);
        rules.add(rule10);
        rules.add(rule11);

        // Ausgabe der hinzugefügten Regeln
        Logger.info("Added rules: ");
        for (IRule r : rules) {
            Logger.info("   - " + r.getClass().getSimpleName());
        }

        // Module erzeugen
        Logger.info("Creating modules...");
        Stats stats = new Stats();
        Formatter formatter = new Formatter();
        Interacter interacter = new Interacter(formatter, stats, null, rules, System.in, System.out);

        // Interaktive Schnittstelle erstellen und starten
        Logger.info("Done. Starting Application ...");
        interacter.startInteractiveLoop();
        Logger.info("Application stopped.");
    }

    // Konfiguriert die Logger-Optionen für Debugging und Regel-/Methodenaufrufe.
    private static void setLoggerValues() {
        Logger.setDebugMode(false);
        Logger.setLogRuleCalls(true);
        Logger.setLogMethodCalls(true);
        Logger.setLogFrequentMethodCalls(false);
        Logger.setDoPrintGrid(false);
    }
}
