package org.I23b_B5;

import org.I23b_B5.rules.*;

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
    }
}
