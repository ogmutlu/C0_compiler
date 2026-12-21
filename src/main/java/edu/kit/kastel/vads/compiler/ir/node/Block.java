package edu.kit.kastel.vads.compiler.ir.node;

import edu.kit.kastel.vads.compiler.ir.IrGraph;

import java.util.ArrayList;
import java.util.List;

public final class Block extends Node {
    private final String label;
    private final List<Phi> phis = new ArrayList<>();
    private final List<Node> nodes = new ArrayList<>();

    public Block(IrGraph graph, String label) {
        super(graph);
        this.label = label;
    }

    public String label() {
        return label;
    }

    public void addPhi(Phi phi) {
        this.phis.add(phi);
    }

    /// {@return the phis of this block that select a value}
    public List<Phi> phis() {
        return List.copyOf(this.phis);
    }

    public void addNode(Node node) {
        this.nodes.add(node);
    }

    public void setNodes(List<Node> nodes) {
        this.nodes.clear();
        this.nodes.addAll(nodes);
    }

    /// {@return the nodes of this block that need code, in execution order once they are scheduled}
    public List<Node> nodes() {
        return List.copyOf(this.nodes);
    }

    /// {@return the blocks that can be executed after this block, which must be scheduled}
    public List<Block> successors() {
        return switch (this.nodes.getLast()) {
            case JumpNode jump -> List.of(jump.to());
            case BranchNode branch -> List.of(branch.trueBlock(), branch.falseBlock());
            default -> List.of();
        };
    }

    /// {@return the operand of the phi in the successor if it is reached from this block}
    public Node phiOperand(Phi phi) {
        return phi.predecessor(phi.block().predecessors().indexOf(this.nodes.getLast()));
    }

    @Override
    protected String info() {
        return "[" + label + "]";
    }
}
