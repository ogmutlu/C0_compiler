package edu.kit.kastel.vads.compiler.ir.node;

import edu.kit.kastel.vads.compiler.parser.type.Type;

public final class FunctionParameterNode extends Node {
    private final String name;
    private final Type type;

    public FunctionParameterNode(String name, Type type, Block block) {
        super(block);
        this.name = name;
        this.type = type;
    }
}
