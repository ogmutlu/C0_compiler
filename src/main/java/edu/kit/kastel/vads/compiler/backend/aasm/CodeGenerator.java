package edu.kit.kastel.vads.compiler.backend.aasm;

import edu.kit.kastel.vads.compiler.backend.regalloc.Register;
import edu.kit.kastel.vads.compiler.ir.IrGraph;
import edu.kit.kastel.vads.compiler.ir.node.AddNode;
import edu.kit.kastel.vads.compiler.ir.node.ArrayElementNode;
import edu.kit.kastel.vads.compiler.ir.node.BinaryOperationNode;
import edu.kit.kastel.vads.compiler.ir.node.BitwiseAndNode;
import edu.kit.kastel.vads.compiler.ir.node.BitwiseNotNode;
import edu.kit.kastel.vads.compiler.ir.node.BitwiseOrNode;
import edu.kit.kastel.vads.compiler.ir.node.BitwiseXorNode;
import edu.kit.kastel.vads.compiler.ir.node.Block;
import edu.kit.kastel.vads.compiler.ir.node.BranchNode;
import edu.kit.kastel.vads.compiler.ir.node.ConstIntNode;
import edu.kit.kastel.vads.compiler.ir.node.DivNode;
import edu.kit.kastel.vads.compiler.ir.node.EqNode;
import edu.kit.kastel.vads.compiler.ir.node.FunctionCallNode;
import edu.kit.kastel.vads.compiler.ir.node.FunctionParameterNode;
import edu.kit.kastel.vads.compiler.ir.node.GeNode;
import edu.kit.kastel.vads.compiler.ir.node.GtNode;
import edu.kit.kastel.vads.compiler.ir.node.JumpNode;
import edu.kit.kastel.vads.compiler.ir.node.LeNode;
import edu.kit.kastel.vads.compiler.ir.node.LoadNode;
import edu.kit.kastel.vads.compiler.ir.node.LogicalNotNode;
import edu.kit.kastel.vads.compiler.ir.node.LtNode;
import edu.kit.kastel.vads.compiler.ir.node.ModNode;
import edu.kit.kastel.vads.compiler.ir.node.MulNode;
import edu.kit.kastel.vads.compiler.ir.node.NeNode;
import edu.kit.kastel.vads.compiler.ir.node.Node;
import edu.kit.kastel.vads.compiler.ir.node.NullCheckNode;
import edu.kit.kastel.vads.compiler.ir.node.Phi;
import edu.kit.kastel.vads.compiler.ir.node.ProjNode;
import edu.kit.kastel.vads.compiler.ir.node.ReturnNode;
import edu.kit.kastel.vads.compiler.ir.node.ShlNode;
import edu.kit.kastel.vads.compiler.ir.node.ShrNode;
import edu.kit.kastel.vads.compiler.ir.node.StartNode;
import edu.kit.kastel.vads.compiler.ir.node.StoreNode;
import edu.kit.kastel.vads.compiler.ir.node.SubNode;
import edu.kit.kastel.vads.compiler.ir.node.UndefNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static edu.kit.kastel.vads.compiler.ir.util.NodeSupport.predecessorSkipProj;

/// Generates x86-64 assembly that follows the System V calling convention.
///
/// The registers rax, rcx and rdx are never allocated and can be used freely while generating
/// the code for a single node.
public class CodeGenerator {

    /// Indexed by the id of the virtual register, starting with the caller-saved registers.
    /// All virtual registers with a higher id are stored on the stack.
    private static final String[] PHYSICAL_REGS = {
        "%r8", "%r9", "%r10", "%r11", "%rsi", "%rdi", "%rbx", "%r12", "%r13", "%r14", "%r15"
    };
    private static final int CALLER_SAVED_REGS = 6;

    private static final String[] ARGUMENT_REGS = {"%rdi", "%rsi", "%rdx", "%rcx", "%r8", "%r9"};

    /// Arrays start with their length, padded to keep the elements aligned
    private static final int ARRAY_HEADER_SIZE = 8;

    private static final String RUNTIME = """
        .global main
        .text
        main:
          subq $8, %rsp
          call _main
          addq $8, %rsp
          ret

        _print:
          subq $8, %rsp
          call putchar@PLT
          movl $0, %eax
          addq $8, %rsp
          ret

        _read:
          jmp getchar@PLT

        _flush:
          subq $8, %rsp
          movq stdout@GOTPCREL(%rip), %rax
          movq (%rax), %rdi
          call fflush@PLT
          movl $0, %eax
          addq $8, %rsp
          ret

        _alloc:
          cmpl $1, %edi
          adcl $0, %edi
          movl %edi, %esi
          movl $1, %edi
          jmp calloc@PLT

        _alloc_array:
          testl %edi, %edi
          js .Labort
          pushq %rbx
          movl %edi, %ebx
          movl %esi, %esi
          imulq %rbx, %rsi
          addq $8, %rsi
          movl $1, %edi
          call calloc@PLT
          movl %ebx, (%rax)
          popq %rbx
          ret

        .Labort:
          andq $-16, %rsp
          call abort@PLT
        """;

    private final StringBuilder builder = new StringBuilder();
    private IrGraph graph;
    private Map<Node, Register> registers;
    private List<String> savedRegisters;

    private record Move(String from, String to) {
    }

    public String generateCode(List<IrGraph> program) {
        this.builder.append(RUNTIME);
        for (IrGraph graph : program) {
            generateForGraph(graph);
        }
        this.builder.append("\n.section .note.GNU-stack,\"\",@progbits\n");
        return this.builder.toString();
    }

    private void emit(String instruction, String... operands) {
        this.builder.append("  ").append(instruction);
        if (operands.length > 0) {
            this.builder.append(" ").append(String.join(", ", operands));
        }
        this.builder.append("\n");
    }

    private void emitLabel(String label) {
        this.builder.append(label).append(":\n");
    }

    private void generateForGraph(IrGraph graph) {
        List<Block> blocks = new NodeCollector(graph).collect();
        this.graph = graph;
        this.registers = new AasmRegisterAllocator(CALLER_SAVED_REGS).allocateRegisters(blocks);

        Set<Integer> ids = new HashSet<>();
        this.registers.values().forEach(register -> ids.add(register.getID()));
        this.savedRegisters = new ArrayList<>();
        int spillSlots = 0;
        for (int id : ids.stream().sorted().toList()) {
            if (id >= PHYSICAL_REGS.length) {
                spillSlots++;
            } else if (id >= CALLER_SAVED_REGS) {
                this.savedRegisters.add(PHYSICAL_REGS[id]);
            }
        }

        this.builder.append("\n");
        emitLabel("_" + graph.name());
        emit("pushq", "%rbp");
        emit("movq", "%rsp", "%rbp");
        int frameSize = Math.ceilDiv(spillSlots + this.savedRegisters.size(), 2) * 16;
        if (frameSize > 0) {
            emit("subq", "$" + frameSize, "%rsp");
        }
        for (int i = 0; i < this.savedRegisters.size(); i++) {
            emit("movq", this.savedRegisters.get(i), stackSlot(i));
        }
        loadParameters(blocks.getFirst());

        for (Block block : blocks) {
            emitLabel(label(block));
            for (Node node : block.nodes()) {
                generateForNode(node);
            }
        }
    }

    private void loadParameters(Block startBlock) {
        List<Move> moves = new ArrayList<>();
        for (Node node : startBlock.nodes()) {
            if (node instanceof FunctionParameterNode parameter) {
                int index = parameter.index();
                String source = index < ARGUMENT_REGS.length
                    ? ARGUMENT_REGS[index]
                    // skip the saved base pointer and the return address
                    : 8 * (index - ARGUMENT_REGS.length + 2) + "(%rbp)";
                moves.add(new Move(source, operand(parameter)));
            }
        }
        parallelMove(moves);
    }

    private String label(Block block) {
        return ".L_" + this.graph.name() + "_" + block.label();
    }

    private static String stackSlot(int slot) {
        return -8 * (slot + 1) + "(%rbp)";
    }

    /// {@return the 64-bit operand that holds the value of the node}
    private String operand(Node node) {
        return switch (node) {
            case ProjNode proj -> operand(proj.predecessor(ProjNode.IN));
            case ConstIntNode constant -> "$" + constant.value();
            case UndefNode _ -> "$0";
            default -> {
                int id = this.registers.get(node).getID();
                yield id < PHYSICAL_REGS.length
                    ? PHYSICAL_REGS[id]
                    : stackSlot(this.savedRegisters.size() + id - PHYSICAL_REGS.length);
            }
        };
    }

    /// {@return the 32-bit operand that holds the value of the node}
    private String operand32(Node node) {
        String operand = operand(node);
        return operand.startsWith("%") ? lowerHalf(operand) : operand;
    }

    private static String lowerHalf(String register) {
        return Character.isDigit(register.charAt(2)) ? register + "d" : "%e" + register.substring(2);
    }

    /// {@return a register that holds the value of the node, which is the scratch register if there is no other one}
    private String inRegister(Node node, String scratch) {
        String operand = operand(node);
        if (operand.startsWith("%")) {
            return operand;
        }
        emit("movq", operand, scratch);
        return scratch;
    }

    private void generateForNode(Node node) {
        switch (node) {
            case AddNode add -> binary(add, "addl");
            case SubNode sub -> binary(sub, "subl");
            case MulNode mul -> binary(mul, "imull");
            case BitwiseAndNode and -> binary(and, "andl");
            case BitwiseXorNode xor -> binary(xor, "xorl");
            case BitwiseOrNode or -> binary(or, "orl");
            case DivNode div -> div(div, "%rax");
            case ModNode mod -> div(mod, "%rdx");
            case ShlNode shl -> shift(shl, "shll");
            case ShrNode shr -> shift(shr, "sarl");
            case LtNode lt -> compare(lt, "setl", false);
            case LeNode le -> compare(le, "setle", false);
            case GtNode gt -> compare(gt, "setg", false);
            case GeNode ge -> compare(ge, "setge", false);
            case EqNode eq -> compare(eq, "sete", eq.wide());
            case NeNode ne -> compare(ne, "setne", ne.wide());
            case BitwiseNotNode not -> {
                emit("movl", operand32(not.predecessor(0)), "%eax");
                emit("notl", "%eax");
                emit("movq", "%rax", operand(not));
            }
            case LogicalNotNode not -> {
                emit("movl", operand32(not.predecessor(0)), "%eax");
                emit("xorl", "$1", "%eax");
                emit("movq", "%rax", operand(not));
            }
            case ReturnNode ret -> {
                emit("movq", operand(ret.predecessor(ReturnNode.RESULT)), "%rax");
                for (int i = 0; i < this.savedRegisters.size(); i++) {
                    emit("movq", stackSlot(i), this.savedRegisters.get(i));
                }
                emit("leave");
                emit("ret");
            }
            case BranchNode branch -> {
                String falseLabel = label(branch.block()) + "_false";
                emit("movl", operand32(branch.condition()), "%eax");
                emit("testl", "%eax", "%eax");
                emit("jz", falseLabel);
                jump(branch.block(), branch.trueBlock());
                emitLabel(falseLabel);
                jump(branch.block(), branch.falseBlock());
            }
            case JumpNode jump -> jump(jump.block(), jump.to());
            case FunctionCallNode call -> call(call);
            case NullCheckNode check ->
                emit("testb", "%al", "(" + inRegister(predecessorSkipProj(check, NullCheckNode.POINTER), "%rax") + ")");
            case ArrayElementNode element -> arrayElement(element);
            case LoadNode load -> {
                String address = inRegister(predecessorSkipProj(load, LoadNode.ADDRESS), "%rax");
                String source = load.offset() + "(" + address + ")";
                emit(load.wide() ? "movq" : "movl", source, load.wide() ? "%rax" : "%eax");
                emit("movq", "%rax", operand(load));
            }
            case StoreNode store -> {
                String value = inRegister(predecessorSkipProj(store, StoreNode.VALUE), "%rcx");
                String address = inRegister(predecessorSkipProj(store, StoreNode.ADDRESS), "%rax");
                String target = store.offset() + "(" + address + ")";
                emit(store.wide() ? "movq" : "movl", store.wide() ? value : lowerHalf(value), target);
            }
            case FunctionParameterNode _ -> {
                // already loaded at the beginning of the function
            }
            case Block _, ProjNode _, StartNode _, Phi _, ConstIntNode _, UndefNode _ ->
                throw new IllegalArgumentException("no code needed for " + node);
        }
    }

    private void binary(BinaryOperationNode node, String opcode) {
        emit("movl", operand32(node.left()), "%eax");
        emit(opcode, operand32(node.right()), "%eax");
        emit("movq", "%rax", operand(node));
    }

    private void div(BinaryOperationNode node, String resultRegister) {
        emit("movl", operand32(node.left()), "%eax");
        emit("movl", operand32(node.right()), "%ecx");
        emit("cltd");
        emit("idivl", "%ecx");
        emit("movq", resultRegister, operand(node));
    }

    private void compare(BinaryOperationNode node, String setInstruction, boolean wide) {
        if (wide) {
            emit("movq", operand(node.left()), "%rax");
            emit("cmpq", operand(node.right()), "%rax");
        } else {
            emit("movl", operand32(node.left()), "%eax");
            emit("cmpl", operand32(node.right()), "%eax");
        }
        emit(setInstruction, "%al");
        emit("movzbl", "%al", "%eax");
        emit("movq", "%rax", operand(node));
    }

    private void shift(BinaryOperationNode node, String opcode) {
        emit("movl", operand32(node.left()), "%eax");
        emit("movl", operand32(node.right()), "%ecx");
        emit(opcode, "%cl", "%eax");
        emit("movq", "%rax", operand(node));
    }

    private void arrayElement(ArrayElementNode node) {
        String array = inRegister(predecessorSkipProj(node, ArrayElementNode.ARRAY), "%rax");
        emit("movl", operand32(node.predecessor(ArrayElementNode.INDEX)), "%ecx");
        // negative indices are larger than any length if they are treated as unsigned
        emit("cmpl", "(" + array + ")", "%ecx");
        emit("jae", ".Labort");
        emit("imulq", "$" + node.elementSize(), "%rcx", "%rcx");
        emit("leaq", ARRAY_HEADER_SIZE + "(" + array + ", %rcx)", "%rax");
        emit("movq", "%rax", operand(node));
    }

    private void call(FunctionCallNode node) {
        List<? extends Node> arguments = node.arguments();
        int stackArguments = Math.max(0, arguments.size() - ARGUMENT_REGS.length);
        int padding = stackArguments % 2;
        if (padding > 0) {
            emit("subq", "$8", "%rsp");
        }
        for (Node argument : arguments.subList(arguments.size() - stackArguments, arguments.size()).reversed()) {
            emit("pushq", operand(argument));
        }
        List<Move> moves = new ArrayList<>();
        for (int i = 0; i < arguments.size() - stackArguments; i++) {
            moves.add(new Move(operand(arguments.get(i)), ARGUMENT_REGS[i]));
        }
        parallelMove(moves);
        emit("call", "_" + node.name());
        if (stackArguments > 0) {
            emit("addq", "$" + 8 * (stackArguments + padding), "%rsp");
        }
        emit("movq", "%rax", operand(node));
    }

    private void jump(Block from, Block to) {
        List<Move> moves = new ArrayList<>();
        for (Phi phi : to.phis()) {
            Node value = from.phiOperand(phi);
            if (!(value instanceof UndefNode)) {
                moves.add(new Move(operand(value), operand(phi)));
            }
        }
        parallelMove(moves);
        emit("jmp", label(to));
    }

    /// Executes all moves as if they happened at the same time.
    private void parallelMove(List<Move> moves) {
        List<Move> pending = new ArrayList<>(moves);
        pending.removeIf(move -> move.from().equals(move.to()));
        while (!pending.isEmpty()) {
            Set<String> sources = new HashSet<>();
            pending.forEach(move -> sources.add(move.from()));
            Move next = pending.stream().filter(move -> !sources.contains(move.to())).findFirst().orElse(null);
            if (next == null) {
                // only cycles are left, so break one of them up by saving a value on the stack until its target is free
                Move first = pending.removeFirst();
                emit("pushq", first.from());
                pending.add(new Move("(%rsp)", first.to()));
            } else {
                pending.remove(next);
                move(next);
            }
        }
    }

    private void move(Move move) {
        if (move.from().equals("(%rsp)")) {
            emit("popq", move.to());
        } else if (move.from().endsWith(")") && move.to().endsWith(")")) {
            emit("movq", move.from(), "%rax");
            emit("movq", "%rax", move.to());
        } else {
            emit("movq", move.from(), move.to());
        }
    }
}
