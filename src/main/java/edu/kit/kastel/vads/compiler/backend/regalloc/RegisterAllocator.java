package edu.kit.kastel.vads.compiler.backend.regalloc;

import edu.kit.kastel.vads.compiler.ir.node.Block;
import edu.kit.kastel.vads.compiler.ir.node.Node;

import java.util.List;
import java.util.Map;

public interface RegisterAllocator {

    /// @param blocks scheduled blocks in reverse postorder
    Map<Node, Register> allocateRegisters(List<Block> blocks);
}
