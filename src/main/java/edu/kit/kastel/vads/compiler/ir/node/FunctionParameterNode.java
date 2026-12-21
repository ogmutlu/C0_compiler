package edu.kit.kastel.vads.compiler.ir.node;

public final class FunctionParameterNode extends Node {
    private final String name;
    private final int index;

    public FunctionParameterNode(Block block, String name, int index) {
        super(block);
        this.name = name;
        this.index = index;
    }

    public int index() {
        return this.index;
    }

    @Override
    protected String info() {
        return "[" + this.name + "]";
    }
}
