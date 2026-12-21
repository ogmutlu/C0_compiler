package edu.kit.kastel.vads.compiler.ir.node;

public final class LoadNode extends Node {
    public static final int ADDRESS = 0;
    public static final int SIDE_EFFECT = 1;
    private final int offset;
    private final boolean wide;

    public LoadNode(Block block, Node address, int offset, boolean wide, Node sideEffect) {
        super(block, address, sideEffect);
        this.offset = offset;
        this.wide = wide;
    }

    public int offset() {
        return this.offset;
    }

    /// {@return whether the value has 64 instead of 32 bits}
    public boolean wide() {
        return this.wide;
    }

    @Override
    protected String info() {
        return "[+" + this.offset + "]";
    }
}
