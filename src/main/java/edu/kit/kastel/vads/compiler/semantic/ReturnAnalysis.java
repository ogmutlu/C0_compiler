package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.parser.ast.BlockTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionTree;
import edu.kit.kastel.vads.compiler.parser.ast.IfTree;
import edu.kit.kastel.vads.compiler.parser.ast.ReturnTree;
import edu.kit.kastel.vads.compiler.parser.ast.StatementTree;
import edu.kit.kastel.vads.compiler.parser.visitor.NoOpVisitor;
import edu.kit.kastel.vads.compiler.parser.visitor.Unit;

/// Checks that every control flow path through a function returns.
class ReturnAnalysis implements NoOpVisitor<Namespace<Void>> {

    @Override
    public Unit visit(FunctionTree functionTree, Namespace<Void> data) {
        if (!returns(functionTree.body())) {
            throw new SemanticException("function " + functionTree.name().name().asString() + " does not return");
        }
        return NoOpVisitor.super.visit(functionTree, data);
    }

    private static boolean returns(StatementTree statement) {
        return switch (statement) {
            case ReturnTree _ -> true;
            case BlockTree block -> block.statements().stream().anyMatch(ReturnAnalysis::returns);
            case IfTree ifTree -> ifTree.elseBranch() != null
                && returns(ifTree.thenBranch())
                && returns(ifTree.elseBranch());
            default -> false;
        };
    }
}
