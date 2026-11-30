package model.expression;

public class TextConstant implements Node {
    private final String value;

    public TextConstant(String value) {
        this.value = value;
    }

    @Override
    public double evaluate() {
        throw new IllegalArgumentException("Cannot evaluate text constant as number: " + value);
    }
}