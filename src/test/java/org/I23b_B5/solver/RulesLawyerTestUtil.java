package org.I23b_B5.solver;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RulesLawyerTestUtil {
    /*
    I'm using this class as a util to mock an entire Grid object since I have to mock it for RulesLawyer tests.
    I need to be able to access 81 mocked grid fields, so I need a fckin class for it.
    Also, no, I'm not okay & please kill me.
    Thanks for giving your attention to this incredibly important matter.
     */

    // creating a mocked grid from a fixed sudoku string since I really don't want to make it dynamic rn
    public static Grid mockGrid() {
        String sudokuString = "123456789456789123789123456234567891567891234891234567345678912678912345912345678";
        String doneString = "0002123456789456789123789123456234567891567891234891234567345678912678912345912345678 gelöst";
        Grid mockGrid = mock(Grid.class);
        ArrayList<Field> fields = mockFields();
        // Mocking getField method
        for (Field field : fields) {
            when(mockGrid.getField(field.getRow(), field.getColumn())).thenReturn(field);
        }
        when(mockGrid.toString()).thenReturn(doneString);
        mockGridCols(mockGrid, fields);
        mockGridRows(mockGrid, fields);
        mockGridBoxes(mockGrid, fields);
        return mockGrid;
    }

    // Mock grid.getrow method
    public static void mockGridRows(Grid mockGrid, ArrayList<Field> fields) {
        for (int i = 0; i < 9; i++) {
            Field[] rowFields = new Field[9];
            for (int j = 0; j < 9; j++) {
                rowFields[j] = fields.get(i * 9 + j);
            }
            when(mockGrid.getRow(i)).thenReturn(rowFields);
        }
    }

    // Mock grid.getcolumn method
    public  static void mockGridCols(Grid mockGrid, ArrayList<Field> fields) {
        for (int i = 0; i < 9; i++) {
            Field[] colFields = new Field[9];
            for (int j = 0; j < 9; j++) {
                colFields[j] = fields.get(j * 9 + i);
            }
            when(mockGrid.getColumn(i)).thenReturn(colFields);
        }
    }

    // Mock grid.getNineBox method
    public static void mockGridBoxes(Grid mockGrid, ArrayList<Field> fields) {
        for (int box = 0; box < 9; box++) {
            Field[] boxFields = new Field[9];
            int idx = 0;

            int startRow = (box / 3) * 3;
            int startCol = (box % 3) * 3;

            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    int row = startRow + r;
                    int col = startCol + c;
                    boxFields[idx++] = fields.get(row * 9 + col);
                }
            }
            when(mockGrid.getNineBox(box)).thenReturn(boxFields);
        }
    }

    // ---------- FIELD FACTORY ----------
    // Mocking Field
    public static Field mockField(int row, int column, int value) {
        Field mockField = mock(Field.class);
        when(mockField.getRow()).thenReturn(row);
        when(mockField.getColumn()).thenReturn(column);
        when(mockField.getValue()).thenReturn(value);
        when(mockField.showCandidates()).thenReturn(new ArrayList<>());
        return mockField;
    }

    // Mocking all 81 Fields for the Grid
    public static ArrayList<Field> mockFields() {
        ArrayList<Field> fields = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                int stringIndex = (i * 9) + j;
                int currentValue = Character.getNumericValue("123456789456789123789123456234567891567891234891234567345678912678912345912345678".charAt(stringIndex));
                fields.add(mockField(i, j, currentValue));
            }
        }
        return fields;
    }

}
