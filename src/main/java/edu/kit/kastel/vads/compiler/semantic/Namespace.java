package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.parser.ast.NameTree;
import edu.kit.kastel.vads.compiler.parser.symbol.Name;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/// A scope that can also see everything in its surrounding scopes.
public class Namespace<T> {

    private final Map<Name, T> content = new HashMap<>();
    private final @Nullable Namespace<T> parent;

    public Namespace() {
        this(null);
    }

    public Namespace(@Nullable Namespace<T> parent) {
        this.parent = parent;
    }

    public void put(NameTree name, T value) {
        this.content.put(name.name(), value);
    }

    public @Nullable T get(NameTree name) {
        return get(name.name());
    }

    public @Nullable T get(Name name) {
        T value = this.content.get(name);
        if (value == null && this.parent != null) {
            return this.parent.get(name);
        }
        return value;
    }
}
