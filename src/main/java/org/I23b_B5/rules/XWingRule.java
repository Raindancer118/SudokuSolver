package org.I23b_B5.rules;

import org.I23b_B5.cli.Logger;
import org.I23b_B5.model.Field;
import org.I23b_B5.solver.IRule;
import org.I23b_B5.model.Grid;

import java.util.Iterator;

public class XWingRule implements IRule {
    private Grid grid;
    private int changesMade = 0;

    public XWingRule() {
        easterEgg();
    }

    @Override
    public int apply(Grid grid) {
        this.grid = grid;
        for (int candidate = 1; candidate <= 9; candidate++) {
            findXWingRows(candidate);
        }
        for (int candidate = 1; candidate <= 9; candidate++) {
            findXWingColumns(candidate);
        }
        return changesMade;
    }

    private void findXWingRows(int candidate) {
        for (int row = 0; row < 9; row++) {
            Field[] fields = grid.getRow(row);
            for (int i = 0; i < fields.length; i++) {
                Field field = fields[i];
                if (field.getValue() == 0 && field.showCandidates().contains(candidate)) {
                    for (int j = i + 1; j < fields.length; j++) {
                        Field field2 = fields[j];
                        if (field2.getValue() == 0 && field2.showCandidates().contains(candidate)) {
                            searchForXWingInOtherRows(candidate, row, i, j);
                            Logger.debug("XWingRule: findXWingRows: Found potential X-Wing with candidate " + candidate + " in rows " + row + " and another row at columns " + i + " and " + j);
                        }
                    }
                }
            }
        }
    }

    private void findXWingColumns(int candidate) {
        for (int col = 0; col < 9; col++) {
            Field[] fields = grid.getColumn(col);
            for (int i = 0; i < fields.length; i++) {
                Field field = fields[i];
                if (field.getValue() == 0 && field.showCandidates().contains(candidate)) {
                    for (int j = i + 1; j < fields.length; j++) {
                        Field field2 = fields[j];
                        if (field2.getValue() == 0 && field2.showCandidates().contains(candidate)) {
                            searchForXWingInOtherColumns(candidate, col, i, j);
                            Logger.debug("XWingRule: findXWingColumns: Found potential X-Wing with candidate " + candidate + " in columns " + col + " and another column at rows " + i + " and " + j);
                        }
                    }
                }
            }
        }
    }

    private void searchForXWingInOtherRows(int candidate, int baseRow, int col1, int col2) {
        for (int row = baseRow + 1; row < 9; row++) {
            Field[] fields = grid.getRow(row);
            if (fields[col1].getValue() == 0 && fields[col1].showCandidates().contains(candidate) &&
                    fields[col2].getValue() == 0 && fields[col2].showCandidates().contains(candidate)) {
                eliminateCandidateInColumns(candidate, baseRow, row, col1, col2);
            }
        }
    }

    private void eliminateCandidateInColumns(int candidate, int row1, int row2, int col1, int col2) {
        for (int row = 0; row < 9; row++) {
            if (row != row1 && row != row2) {
                Field field1 = grid.getField(row, col1);
                Field field2 = grid.getField(row, col2);
                if (field1.getValue() == 0 && field1.showCandidates().contains(candidate)) {
                    field1.removeCandidate(candidate);
                    changesMade++;
                }
                if (field2.getValue() == 0 && field2.showCandidates().contains(candidate)) {
                    field2.removeCandidate(candidate);
                    changesMade++;
                }
            }
        }
    }

    private void searchForXWingInOtherColumns(int candidate, int baseCol, int row1, int row2) {
        for (int col = baseCol + 1; col < 9; col++) {
            Field[] fields = grid.getColumn(col);
            if (fields[row1].getValue() == 0 && fields[row1].showCandidates().contains(candidate) &&
                    fields[row2].getValue() == 0 && fields[row2].showCandidates().contains(candidate)) {
                eliminateCandidateInRows(candidate, baseCol, col, row1, row2);
            }
        }
    }

    private void eliminateCandidateInRows(int candidate, int col1, int col2, int row1, int row2) {
        for (int col = 0; col < 9; col++) {
            if (col != col1 && col != col2) {
                Field field1 = grid.getField(row1, col);
                Field field2 = grid.getField(row2, col);
                if (field1.getValue() == 0 && field1.showCandidates().contains(candidate)) {
                    field1.removeCandidate(candidate);
                    changesMade++;
                }
                if (field2.getValue() == 0 && field2.showCandidates().contains(candidate)) {
                    field2.removeCandidate(candidate);
                    changesMade++;
                }
            }
        }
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