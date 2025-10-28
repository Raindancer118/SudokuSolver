package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Grid;

import java.util.Iterator;

public class XWingRule implements IRule {
    private Grid grid;

    public XWingRule() {
        easterEgg();
    }

    @Override
    public int apply(Grid grid) {
        int changesmade = 0;
        this.grid = grid;
        return changesmade;
    }

    private void findXWingRows(int candidate) {

    }

    private void findXWingColumns(int candidate) {

    }

    private void searchForXWingInOtherRows(int candidate, int baseRow, int col1, int col2) {

    }

    private void eliminateCandidateInColumns(int candidate, int row1, int row2, int col1, int col2) {

    }

    private void searchForXWingInOtherColumns(int candidate, int baseCol, int row1, int row2) {

    }

    private void eliminateCandidateInRows(int candidate, int col1, int col2, int row1, int row2) {

    }

    private void easterEgg() {
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣠⣤⣀⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣀⢿⡤⠤⠬⣉⣉⣿⣿⣆⣀⣠⣤⡀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣴⣶⣦⡄⢠⡄⠀⠀⠀⠀⠀⣤⢶⡿⣾⣿⣿⡿⡷⢦⣾⠿⠿⠛⠻⣿⡿⠆⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣎⡒⠁⢠⢊⠕⠛⠭⣑⠶⠶⣭⣠⠍⣓⠉⠀⠀⣩⣴⠟⠁⠀⠀⠀⠀⠈⠃⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢀⣤⢲⣒⣄⡀⠀⠀⠀⠀⠀⠀⠀⢇⣇⣀⡏⠜⠂⠤⡰⠁⣰⡿⣿⣿⣽⡔⠁⣠⡾⠋⠁⣀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⡞⡰⠁⡠⢒⡭⢕⡢⢄⣠⣤⠒⣭⣵⣞⢶⣯⣝⣒⣤⡥⢤⣿⣿⣿⣿⡿⣿⣿⢿⡻⣽⢿⣿⣽⢲⡦⣤⣀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢯⣇⢰⢡⠧⡀⣠⠞⣩⣭⣶⣭⡒⢭⡿⣿⣞⠛⣯⣷⣾⣿⣿⣿⣟⣿⣿⣽⡞⣿⡱⣏⣻⣭⣷⡻⠾⣿⣿⣷⣄⣴⣤⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⢉⠟⢼⡀⢠⠃⣼⣿⣿⣿⣿⣷⠀⠳⡻⡟⣾⣮⡻⢿⣯⣿⣿⣿⠳⣿⣿⣿⣯⠟⠛⠉⠉⠀⠀⠀⠈⠉⠁⠉⢿⡿⠂");
        Logger.info("⠀⠀⡀⠀⠀⠀⠀⢀⣀⠤⡔⡲⠽⢦⣀⠏⠺⣄⣿⣷⣾⣷⣷⣿⣧⣀⠙⠤⣟⣛⣛⣶⣙⣛⡭⠕⠊⠋⢻⣿⣿⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⢰⣽⠿⣷⡴⣶⣭⣷⣾⣭⡿⠈⢦⣀⣷⣄⢠⣾⣿⣿⣿⣿⣿⣿⣷⣽⣯⣶⣦⣄⡀⠀⠉⠹⢦⣴⣠⡀⡀⡅⠹⣦⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠘⠷⡀⢈⣣⡻⣜⣫⡁⠀⠀⢀⣀⣩⣭⣼⣾⡿⣟⢿⡯⢿⣳⣟⣾⡽⣏⢿⡼⣝⣳⢖⡤⣀⠀⠈⠑⠧⣁⢀⠂⠙⠱⣤⣀⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠹⣳⣿⣿⣮⣽⠶⠾⠛⠛⣩⣟⣟⡳⣭⢛⡿⢾⣹⢟⣽⣯⣿⣽⢾⠧⢟⣭⢯⢟⡾⣽⣫⢶⢤⣄⡀⠙⢣⡦⠖⢋⡥⢭⡓⢄⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠉⠉⣮⣒⡶⡄⢀⣴⡺⣭⠷⣎⢷⣱⠯⠚⣁⣼⡾⣿⣿⣷⣿⣿⠀⠀⠀⠉⠙⠚⠵⢏⣯⡷⡾⣽⠛⠉⠑⠢⣌⠛⢏⠈⠳⠙⢆⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⢿⠟⢯⣵⣿⣳⣽⢲⡏⠟⠚⣁⣴⠾⠛⠛⠿⣿⣷⣿⣿⠟⠀⠀⠀⠀⠀⠀⠀⠀⠀⠉⠉⠛⢿⣶⣤⣀⠀⠑⢄⠃⠀⠀⡠⠃⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⢠⡞⠉⢷⣯⠞⡺⠕⣀⣴⠾⠋⠁⠀⠀⠀⠀⠈⠉⠉⁁⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠉⠛⠛⠷⠦⠵⠖⠋⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠈⠳⡀⠈⢯⣩⣴⠟⠋⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠙⣖⣭⣿⡆⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠻⢿⡿⡇⡀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⣜⣽⣾⡇⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
        Logger.info("⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠘⠋⠙⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀⠀");
    }
}
