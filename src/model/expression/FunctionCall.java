package model.expression;

import parser.AbstractNode;

public class FunctionCall implements Node {
    private final String name;
    private final AbstractNode[] parameters;

    public FunctionCall(String name, AbstractNode[] parameters) {
        this.name = name;
        this.parameters = parameters;
    }

    @Override
    public double evaluate() {
        throw new UnsupportedOperationException("Functions not implemented yet: " + name);
    }
}