package edu.kit.kastel.vads.compiler.ir.node;

import java.util.List;

public final class FunctionCallNode extends Node {
    public static final int SIDE_EFFECT = 0;
    private final String name;

    public FunctionCallNode(Block block, String name, List<Node> arguments, Node sideEffect) {
        super(block, sideEffect);
        this.name = name;
        arguments.forEach(this::addPredecessor);
    }

    public String name() {
        return this.name;
    }

    public List<? extends Node> arguments() {
        return predecessors().subList(SIDE_EFFECT + 1, predecessors().size());
    }

    @Override
    protected String info() {
        return "[" + this.name + "]";
    }
}
