package model.expression;

import model.Cell;
import model.Coordinate;
import model.Spreadsheet;

public class CellReference implements Node {
    private final String reference;
    private final Spreadsheet spreadsheet;

    public CellReference(String reference, Spreadsheet spreadsheet) {
        this.reference = reference;
        this.spreadsheet = spreadsheet;
    }

    public String getReference() {
        return reference;
    }

    @Override
    public double evaluate() {
        if (spreadsheet == null) {
            throw new IllegalStateException("No spreadsheet context available to resolve: " + reference);
        }
        Coordinate coord = Coordinate.fromString(reference);
        return spreadsheet.evaluateCell(coord);
    }
}