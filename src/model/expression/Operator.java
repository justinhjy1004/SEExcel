package model.expression;

public class Operator implements Node {
    private final char symbol;
    private final Node left;
    private final Node right;

    public Operator(char symbol, Node left, Node right) {
        this.symbol = symbol;
        this.left = left;
        this.right = right;
    }

    @Override
    public double evaluate() {
        double leftVal = left.evaluate();
        double rightVal = right.evaluate();

        return switch (symbol) {
            case '+' -> leftVal + rightVal;
            case '-' -> leftVal - rightVal;
            case '*' -> leftVal * rightVal;
            case '/' -> {
                if (rightVal == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                yield leftVal / rightVal;
            }
            default -> throw new IllegalArgumentException("Unknown operator: " + symbol);
        };
    }
}