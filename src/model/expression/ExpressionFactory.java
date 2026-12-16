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
        Node[] arguments = new Node[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            if (!(parameters[i] instanceof Node argument)) {
                return new ErrorNode("Unsupported argument in function " + name + ": " + parameters[i]);
            }
            arguments[i] = argument;
        }
        try {
            return new FunctionCall(name, arguments);
        } catch (IllegalArgumentException e) {
            return new ErrorNode(e.getMessage());
        }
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