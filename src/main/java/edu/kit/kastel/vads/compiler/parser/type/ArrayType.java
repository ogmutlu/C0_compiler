package edu.kit.kastel.vads.compiler.parser.type;

public record ArrayType(Type element) implements Type {
    @Override
    public String asString() {
        return element().asString() + "[]";
    }
}
