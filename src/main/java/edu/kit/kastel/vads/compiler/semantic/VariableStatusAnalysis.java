package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.lexer.Operator;
import edu.kit.kastel.vads.compiler.parser.ast.AllocArrayTree;
import edu.kit.kastel.vads.compiler.parser.ast.ArrayAccessTree;
import edu.kit.kastel.vads.compiler.parser.ast.AssignmentTree;
import edu.kit.kastel.vads.compiler.parser.ast.BinaryOperationTree;
import edu.kit.kastel.vads.compiler.parser.ast.BlockTree;
import edu.kit.kastel.vads.compiler.parser.ast.BreakTree;
import edu.kit.kastel.vads.compiler.parser.ast.ContinueTree;
import edu.kit.kastel.vads.compiler.parser.ast.DeclarationTree;
import edu.kit.kastel.vads.compiler.parser.ast.DereferenceTree;
import edu.kit.kastel.vads.compiler.parser.ast.ExpressionTree;
import edu.kit.kastel.vads.compiler.parser.ast.FieldAccessTree;
import edu.kit.kastel.vads.compiler.parser.ast.ForTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionCallTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionParameterTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionTree;
import edu.kit.kastel.vads.compiler.parser.ast.IdentExpressionTree;
import edu.kit.kastel.vads.compiler.parser.ast.IfTree;
import edu.kit.kastel.vads.compiler.parser.ast.LValueIdentTree;
import edu.kit.kastel.vads.compiler.parser.ast.NameTree;
import edu.kit.kastel.vads.compiler.parser.ast.NoOpTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.ast.ReturnTree;
import edu.kit.kastel.vads.compiler.parser.ast.StatementTree;
import edu.kit.kastel.vads.compiler.parser.ast.TernaryTree;
import edu.kit.kastel.vads.compiler.parser.ast.UnaryOperationTree;
import edu.kit.kastel.vads.compiler.parser.ast.WhileTree;
import edu.kit.kastel.vads.compiler.parser.symbol.Name;
import edu.kit.kastel.vads.compiler.parser.visitor.NoOpVisitor;
import edu.kit.kastel.vads.compiler.parser.visitor.Unit;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/// Checks that variables are initialized on every path before they are used.
/// Expects that all used variables are declared and that no variable shadows another one.
class VariableStatusAnalysis implements NoOpVisitor<VariableStatusAnalysis.Scope> {
    private final Deque<StatementTree> loopSteps = new ArrayDeque<>();

    /// The variables that are declared and initialized at the current point in the program.
    record Scope(Set<Name> declared, Set<Name> initialized) {
        Scope() {
            this(new HashSet<>(), new HashSet<>());
        }

        Scope copy() {
            return new Scope(new HashSet<>(this.declared), new HashSet<>(this.initialized));
        }

        void initializeAll() {
            this.initialized.addAll(this.declared);
        }

        /// Take over what was initialized in an inner scope, except for its own variables.
        void leave(Scope inner) {
            for (Name name : inner.initialized) {
                if (this.declared.contains(name)) {
                    this.initialized.add(name);
                }
            }
        }
    }

    private static void checkInitialized(NameTree name, Scope data) {
        if (!data.initialized().contains(name.name())) {
            throw new SemanticException("Variable " + name.name().asString() + " must be initialized before use at " + name.span());
        }
    }

    @Override
    public Unit visit(ProgramTree programTree, Scope data) {
        for (FunctionTree function : programTree.functions()) {
            function.accept(this, new Scope());
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(FunctionTree functionTree, Scope data) {
        for (FunctionParameterTree parameter : functionTree.parameters()) {
            parameter.accept(this, data);
        }
        return functionTree.body().accept(this, data);
    }

    @Override
    public Unit visit(FunctionParameterTree functionParameterTree, Scope data) {
        data.declared().add(functionParameterTree.name().name());
        data.initialized().add(functionParameterTree.name().name());
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(BlockTree blockTree, Scope data) {
        Scope blockScope = data.copy();
        for (StatementTree statement : blockTree.statements()) {
            statement.accept(this, blockScope);
        }
        data.leave(blockScope);
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(DeclarationTree declarationTree, Scope data) {
        if (declarationTree.initializer() != null) {
            declarationTree.initializer().accept(this, data);
            data.initialized().add(declarationTree.name().name());
        }
        data.declared().add(declarationTree.name().name());
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(AssignmentTree assignmentTree, Scope data) {
        assignmentTree.lValue().accept(this, data);
        assignmentTree.expression().accept(this, data);
        if (assignmentTree.lValue() instanceof LValueIdentTree(var name)) {
            if (assignmentTree.operator().type() != Operator.OperatorType.ASSIGN) {
                checkInitialized(name, data);
            }
            data.initialized().add(name.name());
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(IfTree ifTree, Scope data) {
        ifTree.condition().accept(this, data);
        Scope thenScope = data.copy();
        ifTree.thenBranch().accept(this, thenScope);
        if (ifTree.elseBranch() != null) {
            Scope elseScope = data.copy();
            ifTree.elseBranch().accept(this, elseScope);
            thenScope.initialized().retainAll(elseScope.initialized());
            data.leave(thenScope);
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(WhileTree whileTree, Scope data) {
        whileTree.condition().accept(this, data);
        this.loopSteps.push(new NoOpTree(whileTree.span()));
        whileTree.body().accept(this, data.copy());
        this.loopSteps.pop();
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(ForTree forTree, Scope data) {
        Scope forScope = data.copy();
        forTree.initializer().accept(this, forScope);
        forTree.condition().accept(this, forScope);
        data.leave(forScope);

        this.loopSteps.push(forTree.increment());
        forTree.body().accept(this, forScope);
        this.loopSteps.pop();
        return forTree.increment().accept(this, forScope);
    }

    @Override
    public Unit visit(ContinueTree continueTree, Scope data) {
        // the step statement is executed next, so everything it uses must be initialized here
        this.loopSteps.element().accept(this, data);
        data.initializeAll();
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(BreakTree breakTree, Scope data) {
        data.initializeAll();
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(ReturnTree returnTree, Scope data) {
        returnTree.expression().accept(this, data);
        data.initializeAll();
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(IdentExpressionTree identExpressionTree, Scope data) {
        checkInitialized(identExpressionTree.name(), data);
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(BinaryOperationTree binaryOperationTree, Scope data) {
        binaryOperationTree.lhs().accept(this, data);
        return binaryOperationTree.rhs().accept(this, data);
    }

    @Override
    public Unit visit(UnaryOperationTree unaryOperationTree, Scope data) {
        return unaryOperationTree.expression().accept(this, data);
    }

    @Override
    public Unit visit(TernaryTree ternaryTree, Scope data) {
        ternaryTree.condition().accept(this, data);
        ternaryTree.trueExpr().accept(this, data);
        return ternaryTree.falseExpr().accept(this, data);
    }

    @Override
    public Unit visit(FunctionCallTree functionCallTree, Scope data) {
        for (ExpressionTree argument : functionCallTree.arguments()) {
            argument.accept(this, data);
        }
        return Unit.INSTANCE;
    }

    @Override
    public Unit visit(DereferenceTree dereferenceTree, Scope data) {
        return dereferenceTree.pointer().accept(this, data);
    }

    @Override
    public Unit visit(FieldAccessTree fieldAccessTree, Scope data) {
        return fieldAccessTree.struct().accept(this, data);
    }

    @Override
    public Unit visit(ArrayAccessTree arrayAccessTree, Scope data) {
        arrayAccessTree.array().accept(this, data);
        return arrayAccessTree.index().accept(this, data);
    }

    @Override
    public Unit visit(AllocArrayTree allocArrayTree, Scope data) {
        return allocArrayTree.length().accept(this, data);
    }
}
