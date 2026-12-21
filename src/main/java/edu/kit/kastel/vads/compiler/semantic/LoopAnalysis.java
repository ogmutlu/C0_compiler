package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.parser.ast.BlockTree;
import edu.kit.kastel.vads.compiler.parser.ast.BreakTree;
import edu.kit.kastel.vads.compiler.parser.ast.ContinueTree;
import edu.kit.kastel.vads.compiler.parser.ast.DeclarationTree;
import edu.kit.kastel.vads.compiler.parser.ast.ForTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionTree;
import edu.kit.kastel.vads.compiler.parser.ast.IfTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.ast.StatementTree;
import edu.kit.kastel.vads.compiler.parser.ast.WhileTree;
import edu.kit.kastel.vads.compiler.parser.visitor.NoOpVisitor;
import edu.kit.kastel.vads.compiler.parser.visitor.Unit;

/// Checks that break and continue only occur inside of loops
/// and that the step statement of a for loop is not a declaration.
/// The data is the number of loops around the current statement.
class LoopAnalysis implements NoOpVisitor<Integer> {

    @Override
    public Unit visit(ProgramTree programTree, Integer depth) {
        for (FunctionTree function : programTree.functions()) {
            function.accept(this, depth);
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(FunctionTree functionTree, Integer depth) {
        return functionTree.body().accept(this, depth);
    }

    @Override
    public Unit visit(BlockTree blockTree, Integer depth) {
        for (StatementTree statement : blockTree.statements()) {
            statement.accept(this, depth);
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(IfTree ifTree, Integer depth) {
        ifTree.thenBranch().accept(this, depth);
        if (ifTree.elseBranch() != null) {
            ifTree.elseBranch().accept(this, depth);
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(WhileTree whileTree, Integer depth) {
        return whileTree.body().accept(this, depth + 1);
    }

    @Override
    public Unit visit(ForTree forTree, Integer depth) {
        if (forTree.increment() instanceof DeclarationTree) {
            throw new SemanticException("the step statement in a for loop cannot be a declaration");
        }
        return forTree.body().accept(this, depth + 1);
    }

    @Override
    public Unit visit(BreakTree breakTree, Integer depth) {
        checkInLoop(breakTree, depth);
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(ContinueTree continueTree, Integer depth) {
        checkInLoop(continueTree, depth);
        return Unit.INSTANCE;
    }

    private static void checkInLoop(StatementTree statement, int depth) {
        if (depth == 0) {
            throw new SemanticException("break or continue outside of a loop at " + statement.span());
        }
    }
}
