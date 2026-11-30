package model;

import model.expression.ExpressionFactory;
import model.expression.Node;
import parser.ExpressionBuilder;

public class FormulaContent implements Content {
    private final String formula;
    private final Node root;

    public FormulaContent(String input) {
        this(input, null);
    }

    public FormulaContent(String input, Spreadsheet spreadsheet) {
        this.formula = input;
        String expr = input.startsWith("=") ? input.substring(1) : input;

        ExpressionBuilder builder = new ExpressionBuilder(new ExpressionFactory(spreadsheet));
        builder.buildExpression(expr);
        this.root = (Node) builder.getExpression();
    }

    @Override
    public String getAsString() {
        return formula;
    }

    @Override
    public double getAsNumber() {
        return root.evaluate();
    }
}