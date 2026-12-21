package edu.kit.kastel.vads.compiler.ir.node;

/// The address of an array element. Aborts if the index is out of bounds.
public final class ArrayElementNode extends Node {
    public static final int ARRAY = 0;
    public static final int INDEX = 1;
    public static final int SIDE_EFFECT = 2;
    private final int elementSize;

    public ArrayElementNode(Block block, Node array, Node index, int elementSize, Node sideEffect) {
        super(block, array, index, sideEffect);
        this.elementSize = elementSize;
    }

    public int elementSize() {
        return this.elementSize;
    }

    @Override
    protected String info() {
        return "[size " + this.elementSize + "]";
    }
}
