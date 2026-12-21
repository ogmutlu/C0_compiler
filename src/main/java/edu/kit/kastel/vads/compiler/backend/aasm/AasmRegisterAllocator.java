package edu.kit.kastel.vads.compiler.backend.aasm;

import edu.kit.kastel.vads.compiler.backend.regalloc.Register;
import edu.kit.kastel.vads.compiler.backend.regalloc.RegisterAllocator;
import edu.kit.kastel.vads.compiler.ir.node.Block;
import edu.kit.kastel.vads.compiler.ir.node.BranchNode;
import edu.kit.kastel.vads.compiler.ir.node.FunctionCallNode;
import edu.kit.kastel.vads.compiler.ir.node.JumpNode;
import edu.kit.kastel.vads.compiler.ir.node.Node;
import edu.kit.kastel.vads.compiler.ir.node.NullCheckNode;
import edu.kit.kastel.vads.compiler.ir.node.Phi;
import edu.kit.kastel.vads.compiler.ir.node.ProjNode;
import edu.kit.kastel.vads.compiler.ir.node.ProjNode.SimpleProjectionInfo;
import edu.kit.kastel.vads.compiler.ir.node.ReturnNode;
import edu.kit.kastel.vads.compiler.ir.node.StoreNode;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/// Colors the interference graph greedily. As the program is in SSA form, going through the nodes
/// in an order that respects dominance needs as few registers as possible.
///
/// Values that have to survive a function call never get one of the registers with an id
/// smaller than the number of caller-saved registers.
public class AasmRegisterAllocator implements RegisterAllocator {
    private final int callerSaved;
    private final List<Node> nodes = new ArrayList<>();
    private final Map<Node, Integer> indices = new IdentityHashMap<>();
    private final Map<Block, BitSet> liveIn = new HashMap<>();
    private final List<BitSet> interferences = new ArrayList<>();
    private final BitSet liveAcrossCall = new BitSet();

    public AasmRegisterAllocator(int callerSaved) {
        this.callerSaved = callerSaved;
    }

    @Override
    public Map<Node, Register> allocateRegisters(List<Block> blocks) {
        for (Block block : blocks) {
            block.phis().forEach(this::addNode);
            block.nodes().stream().filter(AasmRegisterAllocator::needsRegister).forEach(this::addNode);
        }
        computeLiveness(blocks);
        blocks.forEach(this::computeInterferences);
        return color();
    }

    private void addNode(Node node) {
        this.indices.put(node, this.nodes.size());
        this.nodes.add(node);
        this.interferences.add(new BitSet());
    }

    private void computeLiveness(List<Block> blocks) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Block block : blocks.reversed()) {
                BitSet live = liveOut(block);
                for (Node node : block.nodes().reversed()) {
                    removeDefinition(node, live);
                    addOperands(node, live);
                }
                changed |= !live.equals(this.liveIn.put(block, live));
            }
        }
    }

    private BitSet liveOut(Block block) {
        BitSet live = new BitSet();
        for (Block successor : block.successors()) {
            BitSet liveInSuccessor = new BitSet();
            liveInSuccessor.or(this.liveIn.getOrDefault(successor, new BitSet()));
            for (Phi phi : successor.phis()) {
                removeDefinition(phi, liveInSuccessor);
            }
            live.or(liveInSuccessor);
            for (Phi phi : successor.phis()) {
                addOperand(block.phiOperand(phi), live);
            }
        }
        return live;
    }

    private void removeDefinition(Node node, BitSet live) {
        Integer index = this.indices.get(node);
        if (index != null) {
            live.clear(index);
        }
    }

    private void addOperands(Node node, BitSet live) {
        for (Node operand : node.predecessors()) {
            addOperand(operand, live);
        }
    }

    private void addOperand(Node operand, BitSet live) {
        if (operand instanceof ProjNode proj) {
            if (proj.projectionInfo() == SimpleProjectionInfo.SIDE_EFFECT) {
                return;
            }
            operand = proj.predecessor(ProjNode.IN);
        }
        Integer index = this.indices.get(operand);
        if (index != null) {
            live.set(index);
        }
    }

    private void computeInterferences(Block block) {
        BitSet live = liveOut(block);
        for (Node node : block.nodes().reversed()) {
            removeDefinition(node, live);
            addInterferences(node, live);
            if (node instanceof FunctionCallNode) {
                this.liveAcrossCall.or(live);
            }
            addOperands(node, live);
        }
        // all phis are written at once when the block is entered
        for (Phi phi : block.phis()) {
            live.set(this.indices.get(phi));
        }
        for (Phi phi : block.phis()) {
            addInterferences(phi, live);
        }
    }

    private void addInterferences(Node node, BitSet live) {
        Integer index = this.indices.get(node);
        if (index == null) {
            return;
        }
        live.stream().filter(other -> other != index).forEach(other -> {
            this.interferences.get(index).set(other);
            this.interferences.get(other).set(index);
        });
    }

    private Map<Node, Register> color() {
        Map<Node, Register> registers = new IdentityHashMap<>();
        for (int i = 0; i < this.nodes.size(); i++) {
            BitSet used = new BitSet();
            this.interferences.get(i).stream()
                .mapToObj(other -> registers.get(this.nodes.get(other)))
                .filter(register -> register != null)
                .forEach(register -> used.set(register.getID()));
            int id = used.nextClearBit(this.liveAcrossCall.get(i) ? this.callerSaved : 0);
            registers.put(this.nodes.get(i), new VirtualRegister(id));
        }
        return registers;
    }

    private static boolean needsRegister(Node node) {
        return !(node instanceof ReturnNode ||
                node instanceof JumpNode ||
                node instanceof BranchNode ||
                node instanceof StoreNode ||
                node instanceof NullCheckNode);
    }
}
