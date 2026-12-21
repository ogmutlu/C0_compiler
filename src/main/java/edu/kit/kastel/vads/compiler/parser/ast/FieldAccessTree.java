package edu.kit.kastel.vads.compiler.parser.ast;

import edu.kit.kastel.vads.compiler.Span;
import edu.kit.kastel.vads.compiler.parser.visitor.Visitor;

public record FieldAccessTree(ExpressionTree struct, NameTree field) implements ExpressionTree, LValueTree {
    @Override
    public Span span() {
        return struct().span().merge(field().span());
    }

    @Override
    public <T, R> R accept(Visitor<T, R> visitor, T data) {
        return visitor.visit(this, data);
    }
}
