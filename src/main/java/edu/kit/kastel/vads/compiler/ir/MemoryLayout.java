package edu.kit.kastel.vads.compiler.ir;

import edu.kit.kastel.vads.compiler.parser.ast.FieldTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.ast.StructTree;
import edu.kit.kastel.vads.compiler.parser.symbol.Name;
import edu.kit.kastel.vads.compiler.parser.type.BasicType;
import edu.kit.kastel.vads.compiler.parser.type.StructType;
import edu.kit.kastel.vads.compiler.parser.type.Type;

import java.util.HashMap;
import java.util.Map;

/// Determines how values are stored in memory. int and bool need 4 bytes, pointers and arrays 8 bytes.
/// Struct fields are stored in the order of their declaration with natural alignment.
public class MemoryLayout {
    private final Map<Name, StructTree> structs = new HashMap<>();
    private final Map<Name, StructLayout> layouts = new HashMap<>();

    private record StructLayout(int size, int alignment, Map<Name, Integer> offsets) {
    }

    public MemoryLayout(ProgramTree program) {
        for (StructTree struct : program.structs()) {
            this.structs.put(struct.name().name(), struct);
        }
    }

    /// {@return whether values of this small type have 64 instead of 32 bits}
    public static boolean isWide(Type type) {
        return !(type instanceof BasicType);
    }

    public int size(Type type) {
        if (type instanceof StructType struct) {
            return layout(struct).size();
        }
        return isWide(type) ? 8 : 4;
    }

    public int offset(StructType struct, Name field) {
        return layout(struct).offsets().get(field);
    }

    private int alignment(Type type) {
        return type instanceof StructType struct ? layout(struct).alignment() : size(type);
    }

    private StructLayout layout(StructType struct) {
        StructLayout layout = this.layouts.get(struct.name());
        if (layout == null) {
            layout = computeLayout(this.structs.get(struct.name()));
            this.layouts.put(struct.name(), layout);
        }
        return layout;
    }

    private StructLayout computeLayout(StructTree struct) {
        int size = 0;
        int alignment = 1;
        Map<Name, Integer> offsets = new HashMap<>();
        for (FieldTree field : struct.fields()) {
            Type type = field.type().type();
            int offset = align(size, alignment(type));
            offsets.put(field.name().name(), offset);
            size = Math.addExact(offset, size(type));
            alignment = Math.max(alignment, alignment(type));
        }
        return new StructLayout(align(size, alignment), alignment, offsets);
    }

    private static int align(int offset, int alignment) {
        return Math.ceilDiv(offset, alignment) * alignment;
    }
}
