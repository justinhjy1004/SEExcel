package model.expression;

import parser.AbstractNode;

public interface Node extends AbstractNode {
    double evaluate();
}