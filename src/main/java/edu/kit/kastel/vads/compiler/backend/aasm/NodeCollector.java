package edu.kit.kastel.vads.compiler.backend.aasm;

import edu.kit.kastel.vads.compiler.ir.IrGraph;
import edu.kit.kastel.vads.compiler.ir.node.Block;
import edu.kit.kastel.vads.compiler.ir.node.BranchNode;
import edu.kit.kastel.vads.compiler.ir.node.ConstIntNode;
import edu.kit.kastel.vads.compiler.ir.node.FunctionParameterNode;
import edu.kit.kastel.vads.compiler.ir.node.JumpNode;
import edu.kit.kastel.vads.compiler.ir.node.Node;
import edu.kit.kastel.vads.compiler.ir.node.Phi;
import edu.kit.kastel.vads.compiler.ir.node.ProjNode;
import edu.kit.kastel.vads.compiler.ir.node.ReturnNode;
import edu.kit.kastel.vads.compiler.ir.node.StartNode;
import edu.kit.kastel.vads.compiler.ir.node.UndefNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/// Collects all blocks with the nodes that need code and brings them into an executable order.
public class NodeCollector {

  private final IrGraph graph;
  private final Set<Block> blocks = new LinkedHashSet<>();

  public NodeCollector(IrGraph graph) {
    this.graph = graph;
  }

  /// {@return all blocks except for the end block in reverse postorder, starting with the start block}
  public List<Block> collect() {
    scan(graph.endBlock(), identitySet());
    blocks.remove(graph.endBlock());
    blocks.forEach(this::toposort);

    List<Block> order = new ArrayList<>();
    postorder(graph.startBlock(), identitySet(), order);
    return order.reversed();
  }

  private static Set<Node> identitySet() {
    return Collections.newSetFromMap(new IdentityHashMap<>());
  }

  private void scan(Node node, Set<Node> visited) {
    if (!visited.add(node)) {
      return;
    }
    for (Node predecessor : node.predecessors()) {
      scan(predecessor, visited);
    }
    scan(node.block(), visited);

    if (node instanceof Block block) {
      this.blocks.add(block);
    } else if (node instanceof Phi phi) {
      if (!phi.isSideEffectPhi()) {
        phi.block().addPhi(phi);
      }
    } else if (!ignore(node)) {
      node.block().addNode(node);
    }
  }

  private void toposort(Block block) {
    Set<Node> visited = identitySet();
    List<Node> order = new ArrayList<>();
    // parameters are available from the beginning, the block is left at the end
    block.nodes().stream().filter(node -> node instanceof FunctionParameterNode)
        .forEach(node -> dfs(node, visited, order));
    block.nodes().stream().filter(node -> !isTerminator(node))
        .forEach(node -> dfs(node, visited, order));
    block.nodes().stream().filter(NodeCollector::isTerminator)
        .forEach(node -> dfs(node, visited, order));
    block.setNodes(order);
  }

  private void dfs(Node node, Set<Node> visited, List<Node> order) {
    if (node instanceof Phi || !visited.add(node)) {
      return;
    }
    for (Node predecessor : node.predecessors()) {
      if (predecessor.block() == node.block()) {
        dfs(predecessor, visited, order);
      }
    }
    if (!ignore(node)) {
      order.add(node);
    }
  }

  private void postorder(Block block, Set<Node> visited, List<Block> order) {
    if (!visited.add(block)) {
      return;
    }
    // visit in reverse order, so that the result is close to the order in the source code
    for (Block successor : block.successors().reversed()) {
      postorder(successor, visited, order);
    }
    order.add(block);
  }

  private static boolean isTerminator(Node node) {
    return node instanceof ReturnNode || node instanceof BranchNode || node instanceof JumpNode;
  }

  /// Constants are used as immediate operands, so they do not need any code on their own.
  private static boolean ignore(Node node) {
    return node instanceof ProjNode
        || node instanceof StartNode
        || node instanceof ConstIntNode
        || node instanceof UndefNode;
  }
}
