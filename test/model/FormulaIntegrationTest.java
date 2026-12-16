package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FormulaIntegrationTest {

    private static final double DELTA = 1e-9;

    @Test
    void testCellReferences() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new NumericalContent(10));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new NumericalContent(5));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new FormulaContent("=A1+B1*2", sheet));

        assertEquals(20.0, sheet.getCell(Coordinate.fromString("C1")).getContent().getAsNumber(), DELTA);
    }

    @Test
    void testChainedCellReferences() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new NumericalContent(3));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=A1*2", sheet));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new FormulaContent("=B1+4", sheet));

        assertEquals(10.0, sheet.getCell(Coordinate.fromString("C1")).getContent().getAsNumber(), DELTA);
    }

    @Test
    void testSelfLoopThrowsError() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new FormulaContent("=A1", sheet));

        assertThrows(CircularDependencyException.class,
                () -> sheet.getCell(Coordinate.fromString("A1")).getContent().getAsNumber());
    }

    @Test
    void testIndirectLoopThrowsError() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new FormulaContent("=B1+1", sheet));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=C1+1", sheet));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new FormulaContent("=A1+1", sheet));

        assertThrows(CircularDependencyException.class,
                () -> sheet.getCell(Coordinate.fromString("A1")).getContent().getAsNumber());
    }

    @Test
    void testDiamondDependencyIsNotALoop() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new NumericalContent(5));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=A1*2", sheet));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new FormulaContent("=A1+3", sheet));
        sheet.getCell(Coordinate.fromString("D1")).setContent(new FormulaContent("=B1+C1", sheet));

        assertEquals(18.0, sheet.getCell(Coordinate.fromString("D1")).getContent().getAsNumber(), DELTA);
    }

    @Test
    void testDisplayShowsComputedValues() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new NumericalContent(4));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=A1/8", sheet));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new TextContent("hello"));

        assertEquals("4", sheet.getDisplayValue(Coordinate.fromString("A1")));
        assertEquals("0.5", sheet.getDisplayValue(Coordinate.fromString("B1")));
        assertEquals("hello", sheet.getDisplayValue(Coordinate.fromString("C1")));
        assertEquals("", sheet.getDisplayValue(Coordinate.fromString("D1")));
    }

    @Test
    void testDisplayShowsCycleErrorForEveryCellInTheLoop() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new FormulaContent("=B1+1", sheet));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=A1+1", sheet));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new FormulaContent("=A1*2", sheet));

        assertEquals("#CYCLE!", sheet.getDisplayValue(Coordinate.fromString("A1")));
        assertEquals("#CYCLE!", sheet.getDisplayValue(Coordinate.fromString("B1")));
        assertEquals("#CYCLE!", sheet.getDisplayValue(Coordinate.fromString("C1")));
    }

    @Test
    void testCycleDoesNotBreakLaterEvaluations() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new FormulaContent("=A1", sheet));
        assertEquals("#CYCLE!", sheet.getDisplayValue(Coordinate.fromString("A1")));

        sheet.getCell(Coordinate.fromString("A1")).setContent(new NumericalContent(7));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=A1+1", sheet));
        assertEquals("8", sheet.getDisplayValue(Coordinate.fromString("B1")));
    }

    @Test
    void testDisplayShowsOtherErrors() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new FormulaContent("=1/0", sheet));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new TextContent("abc"));
        sheet.getCell(Coordinate.fromString("C1")).setContent(new FormulaContent("=B1+1", sheet));

        assertEquals("#DIV/0!", sheet.getDisplayValue(Coordinate.fromString("A1")));
        assertEquals("#ERROR!", sheet.getDisplayValue(Coordinate.fromString("C1")));
    }
}
