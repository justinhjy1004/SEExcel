package model.expression;

public class ErrorNode implements Node {
    private final String detail;

    public ErrorNode(String detail) {
        this.detail = detail;
    }

    @Override
    public double evaluate() {
        throw new IllegalArgumentException("Formula error: " + detail);
    }
}