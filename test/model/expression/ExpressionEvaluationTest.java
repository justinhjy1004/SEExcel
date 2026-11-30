package model.expression;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ExpressionEvaluationTest {

    private static final double DELTA = 1e-9;

    @Test
    void testNumberConstant() {
        Node five = new NumberConstant(5);
        assertEquals(5.0, five.evaluate(), DELTA);
    }

    @Test
    void testSimpleAddition() {
        // 1 + 2
        Node expr = new Operator('+',
                new NumberConstant(1),
                new NumberConstant(2));

        assertEquals(3.0, expr.evaluate(), DELTA);
    }

    @Test
    void testMultiplicationAndAddition() {
        // 3 * 5 + 4 -> (3 * 5) + 4
        Node mult = new Operator('*',
                new NumberConstant(3),
                new NumberConstant(5));
        Node expr = new Operator('+',
                mult,
                new NumberConstant(4));

        assertEquals(19.0, expr.evaluate(), DELTA);
    }

    @Test
    void testSubtractionAndDivision() {
        // (10 - 2) / 4
        Node sub = new Operator('-',
                new NumberConstant(10),
                new NumberConstant(2));
        Node expr = new Operator('/',
                sub,
                new NumberConstant(4));

        assertEquals(2.0, expr.evaluate(), DELTA);
    }

    @Test
    void testDivisionByZeroThrowsException() {
        // 5 / 0
        Node expr = new Operator('/',
                new NumberConstant(5),
                new NumberConstant(0));

        assertThrows(ArithmeticException.class, expr::evaluate);
    }

    @Test
    void testUnknownOperatorThrowsException() {
        Node expr = new Operator('%',
                new NumberConstant(5),
                new NumberConstant(2));

        assertThrows(IllegalArgumentException.class, expr::evaluate);
    }
}