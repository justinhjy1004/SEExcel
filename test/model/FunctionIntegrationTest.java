package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Functions parsed by the provided parser.
 * Note: the provided parser pulls whatever follows a function call's ')' into that call
 * (e.g. "MAX(1;2)+1" or "SUMA(MAX(2;5);1)"), so these tests only put a function call last
 * or wrap it in parentheses. This goes away once the parser is replaced (Shunting Yard).
 */
public class FunctionIntegrationTest {

    private static final double DELTA = 1e-9;

    private static double eval(Spreadsheet sheet, String formula) {
        return new FormulaContent(formula, sheet).getAsNumber();
    }

    private static void set(Spreadsheet sheet, String ref, double value) {
        sheet.getCell(Coordinate.fromString(ref)).setContent(new NumericalContent(value));
    }

    @Test
    void testFunctionsWithNumbers() {
        Spreadsheet sheet = new Spreadsheet();
        assertEquals(6.0, eval(sheet, "=SUMA(1;2;3)"), DELTA);
        assertEquals(1.0, eval(sheet, "=MIN(3;1;2)"), DELTA);
        assertEquals(3.0, eval(sheet, "=MAX(3;1;2)"), DELTA);
        assertEquals(2.0, eval(sheet, "=PROMEDIO(3;1;2)"), DELTA);
    }

    @Test
    void testFunctionsWithCellReferences() {
        Spreadsheet sheet = new Spreadsheet();
        set(sheet, "A1", 10);
        set(sheet, "A2", 4);
        assertEquals(14.0, eval(sheet, "=SUMA(A1;A2)"), DELTA);
        assertEquals(10.0, eval(sheet, "=MAX(A1;A2;7)"), DELTA);
    }

    @Test
    void testNestedFunctions() {
        Spreadsheet sheet = new Spreadsheet();
        assertEquals(6.0, eval(sheet, "=SUMA(1;MAX(2;5))"), DELTA);
        assertEquals(11.0, eval(sheet, "=SUMA(1;(MAX(2;5));(PROMEDIO(4;6)))"), DELTA);
    }

    @Test
    void testFunctionCombinedWithOperators() {
        Spreadsheet sheet = new Spreadsheet();
        assertEquals(4.0, eval(sheet, "=1+MAX(2;3)"), DELTA);
        assertEquals(7.0, eval(sheet, "=(SUMA(1;2))*2+1"), DELTA);
    }

    @Test
    void testFunctionCellDependingOnFormulaCell() {
        Spreadsheet sheet = new Spreadsheet();
        set(sheet, "A1", 3);
        sheet.getCell(Coordinate.fromString("A2")).setContent(new FormulaContent("=A1*2", sheet));
        sheet.getCell(Coordinate.fromString("A3")).setContent(new FormulaContent("=SUMA(A1;A2)", sheet));
        assertEquals(9.0, sheet.getCell(Coordinate.fromString("A3")).getContent().getAsNumber(), DELTA);
    }

    @Test
    void testLoopThroughFunctionIsDetected() {
        Spreadsheet sheet = new Spreadsheet();
        sheet.getCell(Coordinate.fromString("A1")).setContent(new FormulaContent("=MAX(B1;1)", sheet));
        sheet.getCell(Coordinate.fromString("B1")).setContent(new FormulaContent("=SUMA(A1;1)", sheet));
        assertThrows(CircularDependencyException.class,
                () -> sheet.getCell(Coordinate.fromString("A1")).getContent().getAsNumber());
    }

    @Test
    void testUnknownFunctionIsAnError() {
        Spreadsheet sheet = new Spreadsheet();
        assertThrows(IllegalArgumentException.class, () -> eval(sheet, "=FOO(1)"));
    }
}
