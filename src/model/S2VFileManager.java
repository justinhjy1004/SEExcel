package model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class S2VFileManager {

    /**
     * Reads a S2V formatted file and constructs a Spreadsheet.
     *
     * @param filePath The path to the S2V file.
     * @return A populated Spreadsheet instance.
     * @throws IOException If the file cannot be read.
     */
    public static Spreadsheet loadSpreadsheet(String filePath) throws IOException {
        Spreadsheet spreadsheet = new Spreadsheet();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int row = 1; // Spreadsheet rows are 1-indexed

            while ((line = reader.readLine()) != null) {
                List<String> tokens = parseS2VLine(line);

                for (int col = 0; col < tokens.size(); col++) {
                    String token = tokens.get(col);

                    if (token == null || token.isEmpty()) {
                        continue; // Leave as default NoneContent
                    }

                    Coordinate coord = new Coordinate(getColumnName(col), row);
                    Cell cell = spreadsheet.getCell(coord);

                    if (token.startsWith("=")) {
                        // Formulas starting with '=' must have commas converted back to semicolons[cite: 10, 13]
                        String restoredFormula = token.replace(',', ';');
                        cell.setContent(new FormulaContent(restoredFormula, spreadsheet));
                    } else if (isNumeric(token)) {
                        // Strictly numeric values become NumericalContent[cite: 10]
                        cell.setContent(new NumericalContent(Double.parseDouble(token)));
                    } else {
                        // Anything else is treated as TextContent[cite: 10]
                        cell.setContent(new TextContent(token));
                    }
                }
                row++;
            }
        }

        return spreadsheet;
    }

    /**
     * Writes a Spreadsheet to a file in S2V format.
     * Each row ends at its last non-empty cell; rows with no content become empty lines.
     * Function argument separators ';' inside formulas are stored as ','.
     *
     * @param spreadsheet The spreadsheet to store.
     * @param filePath    The path of the file to write.
     * @throws IOException If the file cannot be written.
     */
    public static void saveSpreadsheet(Spreadsheet spreadsheet, String filePath) throws IOException {
        // row -> (column index -> cell text)
        TreeMap<Integer, TreeMap<Integer, String>> rows = new TreeMap<>();
        for (Cell cell : spreadsheet.getNonEmptyCells()) {
            Coordinate coord = cell.getCoordinate();
            rows.computeIfAbsent(coord.row(), r -> new TreeMap<>())
                    .put(getColumnIndex(coord.column()), toS2VToken(cell.getContent()));
        }

        int lastRow = rows.isEmpty() ? 0 : rows.lastKey();

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (int row = 1; row <= lastRow; row++) {
                TreeMap<Integer, String> rowCells = rows.getOrDefault(row, new TreeMap<>());
                int lastCol = rowCells.isEmpty() ? -1 : rowCells.lastKey();

                StringBuilder line = new StringBuilder();
                for (int col = 0; col <= lastCol; col++) {
                    if (col > 0) {
                        line.append(';');
                    }
                    line.append(rowCells.getOrDefault(col, ""));
                }
                writer.println(line);
            }
        }
    }

    private static String toS2VToken(Content content) {
        if (content instanceof FormulaContent) {
            return content.getAsString().replace(';', ',');
        }
        if (content instanceof NumericalContent) {
            double value = content.getAsNumber();
            // Store whole numbers without a trailing ".0" (4 rather than 4.0)
            if (value == Math.rint(value) && !Double.isInfinite(value)) {
                return String.valueOf((long) value);
            }
            return String.valueOf(value);
        }
        String text = content.getAsString();
        // Quote text containing the separator so the loader does not split it
        return text.contains(";") ? "\"" + text + "\"" : text;
    }

    /**
     * Parses a single line separated by semicolons, respecting values enclosed in double quotes.
     */
    private static List<String> parseS2VLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '\"') {
                inQuotes = !inQuotes; // Toggle quote state to ignore delimiters inside
            } else if (c == ';' && !inQuotes) {
                // Semicolon outside of quotes marks the end of a column token[cite: 12]
                tokens.add(currentToken.toString());
                currentToken.setLength(0);
            } else {
                currentToken.append(c);
            }
        }

        // Add the final token (or empty string if line ends with a semicolon)
        tokens.add(currentToken.toString());
        return tokens;
    }

    /**
     * Helper to check if a string strictly represents a valid number.
     */
    private static boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Helper to map 0-indexed integers to column letters (0 -> A, 26 -> AA)[cite: 9].
     * (Replicated from Spreadsheet.java to avoid modifying the existing class scope).
     */
    private static int getColumnIndex(String column) {
        int index = 0;
        for (char c : column.toCharArray()) {
            index = index * 26 + (c - 'A' + 1);
        }
        return index - 1;
    }

    private static String getColumnName(int index) {
        StringBuilder columnName = new StringBuilder();
        int temp = index;
        while (temp >= 0) {
            columnName.insert(0, (char) ('A' + (temp % 26)));
            temp = (temp / 26) - 1;
        }
        return columnName.toString();
    }
}