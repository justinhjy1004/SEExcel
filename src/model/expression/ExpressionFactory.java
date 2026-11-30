package model.expression;

import model.Spreadsheet;
import parser.AbstractFactory;
import parser.AbstractNode;

public class ExpressionFactory implements AbstractFactory {
    private final Spreadsheet spreadsheet;

    public ExpressionFactory(Spreadsheet spreadsheet) {
        this.spreadsheet = spreadsheet;
    }

    @Override
    public AbstractNode buildOperator(char op, AbstractNode left, AbstractNode right) {
        return new Operator(op, (Node) left, (Node) right);
    }

    @Override
    public AbstractNode buildFunction(String name, AbstractNode[] parameters) {
        return new FunctionCall(name, parameters);
    }

    @Override
    public AbstractNode buildNumberConstant(double number) {
        return new NumberConstant(number);
    }

    @Override
    public AbstractNode buildTextConstant(String text) {
        return new TextConstant(text);
    }

    @Override
    public AbstractNode buildCellReference(String reference) {
        return new CellReference(reference, spreadsheet);
    }

    @Override
    public AbstractNode buildError(String detail) {
        return new ErrorNode(detail);
    }
}