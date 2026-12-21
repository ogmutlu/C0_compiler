package edu.kit.kastel.vads.compiler.parser.type;

import edu.kit.kastel.vads.compiler.parser.symbol.Name;

public record StructType(Name name) implements Type {
    @Override
    public String asString() {
        return "struct " + name().asString();
    }

    @Override
    public boolean isSmall() {
        return false;
    }
}
