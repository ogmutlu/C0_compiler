package edu.kit.kastel.vads.compiler.ir.node;

public final class Phi extends Node {

    private final boolean sideEffectPhi;

    public Phi(Block block) {
        this(block, false);
    }

    public Phi(Block block, boolean sideEffectPhi) {
        super(block);
        this.sideEffectPhi = sideEffectPhi;
    }

    public void appendOperand(Node node) {
        addPredecessor(node);
    }

    public boolean isSideEffectPhi() {
        return this.sideEffectPhi;
    }
}
