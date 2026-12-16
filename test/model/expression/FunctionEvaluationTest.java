package model.expression;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FunctionEvaluationTest {

    private static final double DELTA = 1e-9;

    private static Node num(double value) {
        return new NumberConstant(value);
    }

    @Test
    void testSuma() {
        // SUMA(1;2;3)
        Node expr = new FunctionCall(Function.SUMA, num(1), num(2), num(3));
        assertEquals(6.0, expr.evaluate(), DELTA);
    }

    @Test
    void testMin() {
        // MIN(4;-2;7)
        Node expr = new FunctionCall(Function.MIN, num(4), num(-2), num(7));
        assertEquals(-2.0, expr.evaluate(), DELTA);
    }

    @Test
    void testMax() {
        // MAX(4;-2;7)
        Node expr = new FunctionCall(Function.MAX, num(4), num(-2), num(7));
        assertEquals(7.0, expr.evaluate(), DELTA);
    }

    @Test
    void testPromedio() {
        // PROMEDIO(1;2;3;4)
        Node expr = new FunctionCall(Function.PROMEDIO, num(1), num(2), num(3), num(4));
        assertEquals(2.5, expr.evaluate(), DELTA);
    }

    @Test
    void testSingleArgument() {
        // MAX(5)
        assertEquals(5.0, new FunctionCall(Function.MAX, num(5)).evaluate(), DELTA);
    }

    @Test
    void testExpressionAsArgument() {
        // SUMA(1+2;3*4)
        Node expr = new FunctionCall(Function.SUMA,
                new Operator('+', num(1), num(2)),
                new Operator('*', num(3), num(4)));
        assertEquals(15.0, expr.evaluate(), DELTA);
    }

    @Test
    void testNestedFunctions() {
        // SUMA(1;MAX(2;5);PROMEDIO(4;6))
        Node expr = new FunctionCall(Function.SUMA,
                num(1),
                new FunctionCall(Function.MAX, num(2), num(5)),
                new FunctionCall(Function.PROMEDIO, num(4), num(6)));
        assertEquals(11.0, expr.evaluate(), DELTA);
    }

    @Test
    void testFunctionInsideOperator() {
        // 2 * MIN(3;8) + 1
        Node expr = new Operator('+',
                new Operator('*', num(2), new FunctionCall(Function.MIN, num(3), num(8))),
                num(1));
        assertEquals(7.0, expr.evaluate(), DELTA);
    }

    @Test
    void testLookupByNameIsCaseInsensitive() {
        assertEquals(3.0, new FunctionCall("max", num(1), num(3)).evaluate(), DELTA);
    }

    @Test
    void testUnknownFunctionThrows() {
        assertThrows(IllegalArgumentException.class, () -> new FunctionCall("FOO", num(1)));
    }

    @Test
    void testNoArgumentsThrows() {
        assertThrows(IllegalArgumentException.class, () -> new FunctionCall(Function.SUMA));
    }
}
