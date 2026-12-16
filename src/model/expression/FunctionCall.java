package model.expression;

import java.util.Arrays;

public class FunctionCall implements Node {
    private final Function function;
    private final Node[] arguments;

    public FunctionCall(String name, Node... arguments) {
        this(Function.fromName(name), arguments);
    }

    public FunctionCall(Function function, Node... arguments) {
        if (arguments.length == 0) {
            throw new IllegalArgumentException(function + " needs at least one argument");
        }
        this.function = function;
        this.arguments = arguments;
    }

    @Override
    public double evaluate() {
        double[] values = Arrays.stream(arguments)
                .flatMapToDouble(argument -> Arrays.stream(argument.values()))
                .toArray();
        return function.apply(values);
    }
}
