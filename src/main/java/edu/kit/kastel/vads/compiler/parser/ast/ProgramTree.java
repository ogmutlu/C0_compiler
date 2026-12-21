package edu.kit.kastel.vads.compiler.parser.ast;

import edu.kit.kastel.vads.compiler.Span;
import edu.kit.kastel.vads.compiler.parser.visitor.Visitor;

import java.util.List;

public record ProgramTree(List<StructTree> structs, List<FunctionTree> functions, Span span) implements Tree {
    public ProgramTree {
        structs = List.copyOf(structs);
        functions = List.copyOf(functions);
    }

    @Override
    public <T, R> R accept(Visitor<T, R> visitor, T data) {
        return visitor.visit(this, data);
    }
}
