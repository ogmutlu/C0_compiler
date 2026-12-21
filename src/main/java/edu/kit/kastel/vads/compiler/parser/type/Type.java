package edu.kit.kastel.vads.compiler.parser.type;

public sealed interface Type permits BasicType, FunctionType, PointerType, ArrayType, StructType, NullType {
    String asString();

    /// {@return whether values of this type fit into a register}
    default boolean isSmall() {
        return true;
    }
}
