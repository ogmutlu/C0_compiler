package edu.kit.kastel.vads.compiler.parser.type;

/// The type of `NULL`, which is compatible with every pointer type.
public enum NullType implements Type {
    NULL;

    @Override
    public String asString() {
        return name();
    }
}
