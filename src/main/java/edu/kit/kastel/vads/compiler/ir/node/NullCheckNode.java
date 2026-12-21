package edu.kit.kastel.vads.compiler.ir.node;

/// Raises a segmentation fault if the pointer is null.
public final class NullCheckNode extends Node {
    public static final int POINTER = 0;
    public static final int SIDE_EFFECT = 1;

    public NullCheckNode(Block block, Node pointer, Node sideEffect) {
        super(block, pointer, sideEffect);
    }
}
