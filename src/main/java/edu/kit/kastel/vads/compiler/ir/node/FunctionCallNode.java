package edu.kit.kastel.vads.compiler.ir.node;

import java.util.List;

public final class FunctionCallNode extends Node {
    private final String name;
    private final List<Node> arguments;

    public FunctionCallNode(String name, Block block, List<Node> arguments) {
        super(block, arguments.toArray(new Node[0]));
        this.name = name;
        this.arguments = arguments;
    }

    public String name() {
        return name;
    }

    public List<Node> arguments() {
        return arguments;
    }
    
}
