package org.I23b_B5;

import org.I23b_B5.cli.Logger;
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
        XWingRule rule = new XWingRule();
        BasicEliminationRule rule1 = new BasicEliminationRule();
        HiddenPairRule rule2 = new HiddenPairRule();
        HiddenSingleRule rule3 = new HiddenSingleRule();
        HiddenTripleRule rule4 = new HiddenTripleRule();
        NakedTripleRule rule5 = new NakedTripleRule();
        TwinPairRule rule6 = new TwinPairRule();

        // ArrayList for storing and passing the rules
        ArrayList<IRule> rules = new ArrayList<>();

        // Adding the rules to the ArrayList
        rules.add(rule);
        rules.add(rule1);
        rules.add(rule2);
        rules.add(rule3);
        rules.add(rule4);
        rules.add(rule5);
        rules.add(rule6);

        // Printing what rules are being used
        Logger.info("Added rules: ");
        for (IRule r : rules) {
            Logger.info("   - " + r.getClass().getSimpleName());
        }
    }
}
