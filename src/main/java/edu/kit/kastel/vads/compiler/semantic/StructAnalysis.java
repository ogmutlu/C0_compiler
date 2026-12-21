package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.parser.ast.FieldTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.ast.StructTree;
import edu.kit.kastel.vads.compiler.parser.symbol.Name;
import edu.kit.kastel.vads.compiler.parser.type.StructType;
import edu.kit.kastel.vads.compiler.parser.visitor.NoOpVisitor;
import edu.kit.kastel.vads.compiler.parser.visitor.Unit;

import java.util.HashSet;
import java.util.Set;

/// Checks that
/// - structs are not defined twice
/// - field names are unique inside a struct
/// - structs do not contain themselves
class StructAnalysis implements NoOpVisitor<Namespace<StructTree>> {
    private final Set<Name> finished = new HashSet<>();
    private final Set<Name> active = new HashSet<>();

    @Override
    public Unit visit(ProgramTree programTree, Namespace<StructTree> data) {
        for (StructTree struct : programTree.structs()) {
            if (data.get(struct.name()) != null) {
                throw new SemanticException("struct " + struct.name().name().asString() + " is already defined");
            }
            data.put(struct.name(), struct);
        }
        for (StructTree struct : programTree.structs()) {
            struct.accept(this, data);
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(StructTree structTree, Namespace<StructTree> data) {
        Name name = structTree.name().name();
        if (this.finished.contains(name)) {
            return Unit.INSTANCE;
        }
        if (!this.active.add(name)) {
            throw new SemanticException("struct " + name.asString() + " contains itself");
        }
        Set<Name> fields = new HashSet<>();
        for (FieldTree field : structTree.fields()) {
            if (!fields.add(field.name().name())) {
                throw new SemanticException("duplicate field " + field.name().name().asString()
                    + " in struct " + name.asString());
            }
            field.accept(this, data);
        }
        this.active.remove(name);
        this.finished.add(name);
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(FieldTree fieldTree, Namespace<StructTree> data) {
        if (fieldTree.type().type() instanceof StructType(var name)) {
            StructTree struct = data.get(name);
            if (struct == null) {
                throw new SemanticException("struct " + name.asString() + " is not defined");
            }
            struct.accept(this, data);
        }
        return Unit.INSTANCE;
    }
}
