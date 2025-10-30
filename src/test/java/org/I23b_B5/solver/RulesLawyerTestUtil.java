package org.I23b_B5.solver;

import org.I23b_B5.model.Field;
import org.I23b_B5.model.Grid;
import java.util.ArrayList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Utility class for mocking a Grid object and its associated methods for testing purposes.
 * Provides methods to create mocked Grid instances, rows, columns, nine-boxes, and fields.
 */
public class RulesLawyerTestUtil {

    /**
     * Creates a mocked Grid object with predefined values and behavior.
     * The mocked Grid includes 81 fields and methods for accessing rows, columns, and nine-boxes.
     *
     * @return A mocked Grid object.
     */
    public static Grid mockGrid() {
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

    /**
     * Mocks the getRow method of the Grid object to return rows of fields.
     *
     * @param mockGrid The mocked Grid object.
     * @param fields   The list of mocked fields.
     */
    public static void mockGridRows(Grid mockGrid, ArrayList<Field> fields) {
        for (int i = 0; i < 9; i++) {
            Field[] rowFields = new Field[9];
            for (int j = 0; j < 9; j++) {
                rowFields[j] = fields.get(i * 9 + j);
            }
            when(mockGrid.getRow(i)).thenReturn(rowFields);
        }
    }

    /**
     * Mocks the getColumn method of the Grid object to return columns of fields.
     *
     * @param mockGrid The mocked Grid object.
     * @param fields   The list of mocked fields.
     */
    public static void mockGridCols(Grid mockGrid, ArrayList<Field> fields) {
        for (int i = 0; i < 9; i++) {
            Field[] colFields = new Field[9];
            for (int j = 0; j < 9; j++) {
                colFields[j] = fields.get(j * 9 + i);
            }
            when(mockGrid.getColumn(i)).thenReturn(colFields);
        }
    }

    /**
     * Mocks the getNineBox method of the Grid object to return nine-boxes of fields.
     *
     * @param mockGrid The mocked Grid object.
     * @param fields   The list of mocked fields.
     */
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

    /**
     * Creates a mocked Field object with predefined row, column, and value.
     *
     * @param row    The row index of the field.
     * @param column The column index of the field.
     * @param value  The value of the field.
     * @return A mocked Field object.
     */
    public static Field mockField(int row, int column, int value) {
        Field mockField = mock(Field.class);
        when(mockField.getRow()).thenReturn(row);
        when(mockField.getColumn()).thenReturn(column);
        when(mockField.getValue()).thenReturn(value);
        when(mockField.showCandidates()).thenReturn(new ArrayList<>());
        return mockField;
    }

    /**
     * Creates a list of 81 mocked Field objects representing a Sudoku grid.
     * The fields are initialized with predefined values.
     *
     * @return A list of mocked Field objects.
     */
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
