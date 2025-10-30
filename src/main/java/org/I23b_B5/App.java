package org.I23b_B5;

import org.I23b_B5.cli.Interacter;
import org.I23b_B5.cli.Logger;
import org.I23b_B5.io.Formatter;
import org.I23b_B5.io.IO;
import org.I23b_B5.model.Stats;
import org.I23b_B5.rules.*;
import org.I23b_B5.solver.IRule;

import java.util.ArrayList;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        setLoggerValues();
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

        // ArrayList for storing and passing the rules
        ArrayList<IRule> rules = new ArrayList<>();

        // Adding the rules to the ArrayList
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

        // Printing what rules are being used
        Logger.info("Added rules: ");
        for (IRule r : rules) {
            Logger.info("   - " + r.getClass().getSimpleName());
        }

        // Creating modules
        Logger.info("Creating modules...");
        Stats stats = new Stats();
        Formatter formatter = new Formatter();
        Interacter interacter = new Interacter(formatter, stats, null, rules, System.in, System.out);
        Logger.info("Done. Starting Application ...");
        interacter.startInteractiveLoop();
        Logger.info("Application stopped.");
    }

    private static void setLoggerValues() {
        Logger.setDebugMode(true);
        Logger.setLogRuleCalls(true);
        Logger.setLogMethodCalls(true);
        Logger.setLogFrequentMethodCalls(false);
    }
}
