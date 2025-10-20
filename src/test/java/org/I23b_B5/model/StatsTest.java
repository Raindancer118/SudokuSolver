package org.I23b_B5.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StatsTest {
    private Stats stats = new Stats();


    @BeforeEach
    public void setUp() {
        this.stats = new Stats();
    }


    @Test
    public void testInitialCountsAreZero() {
        assertEquals(0, stats.getRulesCount(), "Initial rules count should be 0");
        assertEquals(0, stats.getSolvedPuzzles(), "Initial solved puzzles count should be 0");
        assertEquals(0, stats.getNotSolvedPuzzles(), "Initial not solved puzzles count should be 0");
        assertEquals(0, stats.getFailedPuzzles(), "Initial failed puzzles count should be 0");
    }

    @Test
    public void testAddRuleCountIncrementsCorrectly() {
        stats.addRuleCount(10);
        assertEquals(10, stats.getRulesCount(), "Rules count should be 10 after one addition");
    }


    @Test
    public void testAddRuleCountAccumulates() {
        stats.addRuleCount(10);
        stats.addRuleCount(5);
        assertEquals(15, stats.getRulesCount(), "Rules count should accumulate to 15");
    }


    @Test
    public void testAddRuleCountWithZeroHasNoEffect() {
        stats.addRuleCount(15);
        stats.addRuleCount(0); // Testaktion
        assertEquals(15, stats.getRulesCount(), "Adding 0 should have no effect");
    }


    @Test
    public void testAddRuleCountWithNegativeHasNoEffect() {
        stats.addRuleCount(15);
        stats.addRuleCount(-5); // Testaktion
        // Die Implementierung in der Aufgabe (if (n > 0)) sorgt dafür, dass sich der Zähler nicht ändert.
        assertEquals(15, stats.getRulesCount(), "Adding a negative value should have no effect");
    }


    @Test
    public void testRecordSolvedPuzzle() {
        stats.recordSolvedPuzzle();
        stats.recordSolvedPuzzle();
        assertEquals(2, stats.getSolvedPuzzles(), "Solved puzzles should be 2");
    }


    @Test
    public void testRecordNotSolvedPuzzle() {
        stats.recordNotSolvedPuzzle();
        assertEquals(1, stats.getNotSolvedPuzzles(), "Not solved puzzles should be 1");
    }


    @Test
    public void testRecordFailedPuzzle() {
        stats.recordFailedPuzzle();
        assertEquals(1, stats.getFailedPuzzles(), "Failed puzzles should be 1");
    }


    @Test
    public void testFormatSummary() {
        // Zustand einrichten
        stats.recordSolvedPuzzle();
        stats.recordNotSolvedPuzzle();
        stats.recordFailedPuzzle();
        stats.addRuleCount(500);


        String expectedSummary =
                "3 Sudokus\n"
                        + "1 gelöst\n"
                        + "1 nicht gelöst\n"
                        + "1 fehlerhaft\n"
                        + "500 Regelanwendungen";

        // Hinweis: Abhängig von der tatsächlichen formatSummary Implementierung (mit oder ohne Leerzeichen/Umbruch)
        assertEquals(expectedSummary, stats.formatSummary().trim(),
                "Summary format should match the specification.");
    }}
