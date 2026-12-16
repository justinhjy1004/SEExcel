package model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public class Spreadsheet {
    private final Map<Coordinate, Cell> cells;
    private final Set<Coordinate> evaluating = new HashSet<>();

    public Spreadsheet() {
        this.cells = new HashMap<>();
        initializeGrid();
    }

    private void initializeGrid() {
        for (char col = 'A'; col <= 'Z'; col++) {
            String columnStr = String.valueOf(col);
            for (int row = 1; row <= 26; row++) {
                Coordinate coord = new Coordinate(columnStr, row);
                cells.put(coord, new Cell(coord));
            }
        }
    }

    public Cell getCell(Coordinate coordinate) {
        // If a cell is requested outside the initial A1:Z26 grid, create it dynamically
        return cells.computeIfAbsent(coordinate, Cell::new);
    }

    public List<Cell> getNonEmptyCells() {
        return cells.values().stream()
                .filter(cell -> !(cell.getContent() instanceof NoneContent))
                .toList();
    }

    public void printAsString() {
        printAsString(10, 10);
    }

    public void printAsString(int numCols, int numRows) {
        System.out.println("\n--- Spreadsheet View ---");

        // Print column headers
        System.out.print(String.format("%-8s", ""));
        for (int c = 0; c < numCols; c++) {
            System.out.print(String.format("| %-12s", getColumnName(c)));
        }
        System.out.println("|");

        // Print rows and cell contents
        for (int r = 1; r <= numRows; r++) {
            System.out.print(String.format("%-8d", r));
            for (int c = 0; c < numCols; c++) {
                Coordinate coord = new Coordinate(getColumnName(c), r);
                String displayValue = getDisplayValue(coord);

                // Truncate long strings for cleaner console output
                if (displayValue.length() > 12) {
                    displayValue = displayValue.substring(0, 9) + "...";
                }
                System.out.print(String.format("| %-12s", displayValue));
            }
            System.out.println("|");
        }
        System.out.println("------------------------\n");
    }

    // Helper to generate sequences of letters for columns (A, B, ..., Z, AA, AB)[cite: 1]
    private String getColumnName(int index) {
        StringBuilder columnName = new StringBuilder();
        int temp = index;
        while (temp >= 0) {
            columnName.insert(0, (char) ('A' + (temp % 26)));
            temp = (temp / 26) - 1;
        }
        return columnName.toString();
    }

    /**
     * The text shown for a cell: formulas are evaluated, and an evaluation failure is shown as an error
     * marker instead of propagating (#CYCLE! for a circular reference, #DIV/0! for division by zero,
     * #ERROR! for anything else, e.g. text used as a number or an unknown function).
     */
    public String getDisplayValue(Coordinate coordinate) {
        Content content = getCell(coordinate).getContent();
        if (content instanceof NumericalContent) {
            return formatNumber(content.getAsNumber());
        }
        if (!(content instanceof FormulaContent)) {
            return content.getAsString();
        }
        try {
            return formatNumber(evaluateCell(coordinate));
        } catch (CircularDependencyException e) {
            return "#CYCLE!";
        } catch (ArithmeticException e) {
            return "#DIV/0!";
        } catch (RuntimeException e) {
            return "#ERROR!";
        }
    }

    private static String formatNumber(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return String.valueOf((long) value); // 4 rather than 4.0
        }
        return String.valueOf(value);
    }

    public double evaluateCell(Coordinate coordinate) {
        if (!evaluating.add(coordinate)) {
            throw new CircularDependencyException("Circular dependency detected at cell: " + coordinate.column() + coordinate.row());
        }
        try {
            return getCell(coordinate).getContent().getAsNumber();
        } finally {
            evaluating.remove(coordinate);
        }
    }
}