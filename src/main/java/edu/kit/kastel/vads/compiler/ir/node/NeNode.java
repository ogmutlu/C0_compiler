package edu.kit.kastel.vads.compiler.ir.node;

public final class NeNode extends BinaryOperationNode {
    private final boolean wide;

    public NeNode(Block block, Node left, Node right, boolean wide) {
        super(block, left, right);
        this.wide = wide;
    }

    /// {@return whether the operands have 64 instead of 32 bits}
    public boolean wide() {
        return this.wide;
    }
}
