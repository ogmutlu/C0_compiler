package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.parser.ast.ExpressionTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.type.Type;
import edu.kit.kastel.vads.compiler.parser.visitor.RecursivePostorderVisitor;

import java.util.Map;

public class SemanticAnalysis {

    private final ProgramTree program;

    public SemanticAnalysis(ProgramTree program) {
        this.program = program;
    }

    /// {@return the types of all expressions in the program, compared by identity}
    public Map<ExpressionTree, Type> analyze() {
        this.program.accept(new RecursivePostorderVisitor<>(new IntegerLiteralRangeAnalysis()), new Namespace<>());
        this.program.accept(new LoopAnalysis(), 0);
        this.program.accept(new RecursivePostorderVisitor<>(new ReturnAnalysis()), new Namespace<>());
        this.program.accept(new StructAnalysis(), new Namespace<>());
        TypeCheckingAnalysis typeChecking = new TypeCheckingAnalysis();
        this.program.accept(typeChecking, new Namespace<>());
        this.program.accept(new VariableStatusAnalysis(), new VariableStatusAnalysis.Scope());
        return typeChecking.types();
    }

}
