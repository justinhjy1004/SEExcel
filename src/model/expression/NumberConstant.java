package model.expression;

public class NumberConstant implements Node {
    private final double value;

    public NumberConstant(double value) {
        this.value = value;
    }

    @Override
    public double evaluate() {
        return value;
    }
}