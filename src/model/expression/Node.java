package model.expression;

import parser.AbstractNode;

public interface Node extends AbstractNode {
    double evaluate();

    /**
     * The values this node contributes as a function argument.
     * A plain expression contributes its single value; a range (later) will contribute one per cell.
     */
    default double[] values() {
        return new double[]{evaluate()};
    }
}
