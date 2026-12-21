package edu.kit.kastel.vads.compiler.parser.type;

public record PointerType(Type target) implements Type {
    @Override
    public String asString() {
        return target().asString() + "*";
    }
}
