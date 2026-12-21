package edu.kit.kastel.vads.compiler.semantic;

import edu.kit.kastel.vads.compiler.lexer.KeywordType;
import edu.kit.kastel.vads.compiler.lexer.Operator.OperatorType;
import edu.kit.kastel.vads.compiler.parser.ast.*;
import edu.kit.kastel.vads.compiler.parser.symbol.Name;
import edu.kit.kastel.vads.compiler.parser.type.ArrayType;
import edu.kit.kastel.vads.compiler.parser.type.BasicType;
import edu.kit.kastel.vads.compiler.parser.type.FunctionType;
import edu.kit.kastel.vads.compiler.parser.type.NullType;
import edu.kit.kastel.vads.compiler.parser.type.PointerType;
import edu.kit.kastel.vads.compiler.parser.type.StructType;
import edu.kit.kastel.vads.compiler.parser.type.Type;
import edu.kit.kastel.vads.compiler.parser.visitor.Visitor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/// Checks that
/// - all used variables, functions and structs are defined exactly once
/// - all expressions and statements are well-typed
/// - there is a valid main function
public class TypeCheckingAnalysis implements Visitor<Namespace<Type>, Type> {
    private final Map<ExpressionTree, Type> types = new IdentityHashMap<>();
    private final Map<String, FunctionType> functions = new HashMap<>();
    private final Map<Name, StructTree> structs = new HashMap<>();
    private @Nullable Type returnType;

    public Map<ExpressionTree, Type> types() {
        return this.types;
    }

    private Type typed(ExpressionTree expression, Type type) {
        this.types.put(expression, type);
        return type;
    }

    /// {@return the type that values of both types can have, or null if there is none}
    private static @Nullable Type unify(Type a, Type b) {
        if (a.equals(b)) {
            return a;
        }
        if (a == NullType.NULL && b instanceof PointerType) {
            return b;
        }
        if (b == NullType.NULL && a instanceof PointerType) {
            return a;
        }
        return null;
    }

    private static void expect(Type expected, Type actual, Tree tree) {
        if (unify(expected, actual) == null) {
            throw new SemanticException("expected type " + expected.asString() + " but got " + actual.asString()
                + " at " + tree.span());
        }
    }

    private static void expectSmall(Type type, Tree tree) {
        if (!type.isSmall()) {
            throw new SemanticException("type " + type.asString() + " is not a small type at " + tree.span());
        }
    }

    @Override
    public Type visit(BinaryOperationTree binaryOperationTree, Namespace<Type> data) {
        Type lhsType = binaryOperationTree.lhs().accept(this, data);
        Type rhsType = binaryOperationTree.rhs().accept(this, data);

        return typed(binaryOperationTree, switch (binaryOperationTree.operatorType()) {
            case LOGICAL_AND, LOGICAL_OR -> {
                expect(BasicType.BOOL, lhsType, binaryOperationTree.lhs());
                expect(BasicType.BOOL, rhsType, binaryOperationTree.rhs());
                yield BasicType.BOOL;
            }
            case LT, LE, GT, GE -> {
                expect(BasicType.INT, lhsType, binaryOperationTree.lhs());
                expect(BasicType.INT, rhsType, binaryOperationTree.rhs());
                yield BasicType.BOOL;
            }
            case EQ, NE -> {
                expectSmall(lhsType, binaryOperationTree.lhs());
                expect(lhsType, rhsType, binaryOperationTree);
                yield BasicType.BOOL;
            }
            default -> {
                expect(BasicType.INT, lhsType, binaryOperationTree.lhs());
                expect(BasicType.INT, rhsType, binaryOperationTree.rhs());
                yield BasicType.INT;
            }
        });
    }

    @Override
    public Type visit(LiteralTree literalTree, Namespace<Type> data) {
        return typed(literalTree, BasicType.INT);
    }

    @Override
    public Type visit(UnaryOperationTree unaryOperationTree, Namespace<Type> data) {
        Type type = unaryOperationTree.operatorType() == OperatorType.LOGICAL_NOT ? BasicType.BOOL : BasicType.INT;
        expect(type, unaryOperationTree.expression().accept(this, data), unaryOperationTree);
        return typed(unaryOperationTree, type);
    }

    @Override
    public Type visit(BooleanLiteralTree booleanLiteralTree, Namespace<Type> data) {
        return typed(booleanLiteralTree, BasicType.BOOL);
    }

    @Override
    public Type visit(NullTree nullTree, Namespace<Type> data) {
        return typed(nullTree, NullType.NULL);
    }

    @Override
    public Type visit(TernaryTree ternaryTree, Namespace<Type> data) {
        expect(BasicType.BOOL, ternaryTree.condition().accept(this, data), ternaryTree.condition());
        Type trueType = ternaryTree.trueExpr().accept(this, data);
        Type falseType = ternaryTree.falseExpr().accept(this, data);
        expectSmall(trueType, ternaryTree.trueExpr());
        expect(trueType, falseType, ternaryTree);
        return typed(ternaryTree, unify(trueType, falseType));
    }

    @Override
    public Type visit(IdentExpressionTree identExpressionTree, Namespace<Type> data) {
        return typed(identExpressionTree, variableType(identExpressionTree.name(), data));
    }

    @Override
    public Type visit(LValueIdentTree lValueIdentTree, Namespace<Type> data) {
        return variableType(lValueIdentTree.name(), data);
    }

    private static Type variableType(NameTree name, Namespace<Type> data) {
        Type type = data.get(name);
        if (type == null) {
            throw new SemanticException("Variable not declared: " + name.name().asString() + " at " + name.span());
        }
        return type;
    }

    @Override
    public Type visit(DereferenceTree dereferenceTree, Namespace<Type> data) {
        Type type = dereferenceTree.pointer().accept(this, data);
        if (!(type instanceof PointerType(var target))) {
            throw new SemanticException("cannot dereference " + type.asString() + " at " + dereferenceTree.span());
        }
        return typed(dereferenceTree, target);
    }

    @Override
    public Type visit(FieldAccessTree fieldAccessTree, Namespace<Type> data) {
        Type type = fieldAccessTree.struct().accept(this, data);
        if (!(type instanceof StructType(var name))) {
            throw new SemanticException("cannot access field of " + type.asString() + " at " + fieldAccessTree.span());
        }
        for (FieldTree field : this.structs.get(name).fields()) {
            if (field.name().name().equals(fieldAccessTree.field().name())) {
                return typed(fieldAccessTree, field.type().type());
            }
        }
        throw new SemanticException(type.asString() + " has no field " + fieldAccessTree.field().name().asString()
            + " at " + fieldAccessTree.span());
    }

    @Override
    public Type visit(ArrayAccessTree arrayAccessTree, Namespace<Type> data) {
        Type type = arrayAccessTree.array().accept(this, data);
        if (!(type instanceof ArrayType(var element))) {
            throw new SemanticException("cannot index into " + type.asString() + " at " + arrayAccessTree.span());
        }
        expect(BasicType.INT, arrayAccessTree.index().accept(this, data), arrayAccessTree.index());
        return typed(arrayAccessTree, element);
    }

    @Override
    public Type visit(AllocTree allocTree, Namespace<Type> data) {
        return typed(allocTree, new PointerType(allocTree.type().accept(this, data)));
    }

    @Override
    public Type visit(AllocArrayTree allocArrayTree, Namespace<Type> data) {
        Type element = allocArrayTree.type().accept(this, data);
        expect(BasicType.INT, allocArrayTree.length().accept(this, data), allocArrayTree.length());
        return typed(allocArrayTree, new ArrayType(element));
    }

    @Override
    public Type visit(FunctionCallTree functionCallTree, Namespace<Type> data) {
        String name = functionCallTree.name().name().asString();
        FunctionType function = this.functions.get(name);
        if (function == null) {
            throw new SemanticException("Function not defined: " + name + " at " + functionCallTree.span());
        }
        List<ExpressionTree> arguments = functionCallTree.arguments();
        if (function.parameters().size() != arguments.size()) {
            throw new SemanticException("wrong number of arguments for " + name + " at " + functionCallTree.span());
        }
        for (int i = 0; i < arguments.size(); i++) {
            expect(function.parameters().get(i), arguments.get(i).accept(this, data), arguments.get(i));
        }
        return typed(functionCallTree, function.returnType());
    }

    @Override
    public Type visit(DeclarationTree declarationTree, Namespace<Type> data) {
        Type declaredType = declarationTree.type().accept(this, data);
        if (declarationTree.initializer() != null) {
            expect(declaredType, declarationTree.initializer().accept(this, data), declarationTree.initializer());
        }
        declare(declarationTree.name(), declaredType, data);
        return declaredType;
    }

    private static void declare(NameTree name, Type type, Namespace<Type> data) {
        expectSmall(type, name);
        if (data.get(name) != null) {
            throw new SemanticException("Variable already declared: " + name.name().asString() + " at " + name.span());
        }
        data.put(name, type);
    }

    @Override
    public Type visit(AssignmentTree assignmentTree, Namespace<Type> data) {
        Type lValueType = assignmentTree.lValue().accept(this, data);
        Type expressionType = assignmentTree.expression().accept(this, data);
        expectSmall(lValueType, assignmentTree.lValue());
        if (assignmentTree.operator().type() != OperatorType.ASSIGN) {
            expect(BasicType.INT, lValueType, assignmentTree.lValue());
        }
        expect(lValueType, expressionType, assignmentTree);
        return lValueType;
    }

    @Override
    public Type visit(BlockTree blockTree, Namespace<Type> data) {
        Namespace<Type> blockScope = new Namespace<>(data);
        for (StatementTree statement : blockTree.statements()) {
            statement.accept(this, blockScope);
        }
        return BasicType.INT;
    }

    @Override
    public Type visit(IfTree ifTree, Namespace<Type> data) {
        expect(BasicType.BOOL, ifTree.condition().accept(this, data), ifTree.condition());
        ifTree.thenBranch().accept(this, new Namespace<>(data));
        if (ifTree.elseBranch() != null) {
            ifTree.elseBranch().accept(this, new Namespace<>(data));
        }
        return BasicType.INT;
    }

    @Override
    public Type visit(WhileTree whileTree, Namespace<Type> data) {
        expect(BasicType.BOOL, whileTree.condition().accept(this, data), whileTree.condition());
        whileTree.body().accept(this, new Namespace<>(data));
        return BasicType.INT;
    }

    @Override
    public Type visit(ForTree forTree, Namespace<Type> data) {
        Namespace<Type> forScope = new Namespace<>(data);
        forTree.initializer().accept(this, forScope);
        expect(BasicType.BOOL, forTree.condition().accept(this, forScope), forTree.condition());
        forTree.increment().accept(this, forScope);
        forTree.body().accept(this, new Namespace<>(forScope));
        return BasicType.INT;
    }

    @Override
    public Type visit(ReturnTree returnTree, Namespace<Type> data) {
        expect(this.returnType, returnTree.expression().accept(this, data), returnTree);
        return this.returnType;
    }

    @Override
    public Type visit(ContinueTree continueTree, Namespace<Type> data) {
        return BasicType.INT;
    }

    @Override
    public Type visit(BreakTree breakTree, Namespace<Type> data) {
        return BasicType.INT;
    }

    @Override
    public Type visit(NoOpTree noOpTree, Namespace<Type> data) {
        return BasicType.INT;
    }

    @Override
    public Type visit(NameTree nameTree, Namespace<Type> data) {
        return BasicType.INT;
    }

    @Override
    public Type visit(TypeTree typeTree, Namespace<Type> data) {
        checkDefined(typeTree.type(), typeTree);
        return typeTree.type();
    }

    private void checkDefined(Type type, TypeTree typeTree) {
        switch (type) {
            case PointerType(var target) -> checkDefined(target, typeTree);
            case ArrayType(var element) -> checkDefined(element, typeTree);
            case StructType(var name) when !this.structs.containsKey(name) ->
                throw new SemanticException(type.asString() + " is not defined at " + typeTree.span());
            default -> {
            }
        }
    }

    @Override
    public Type visit(FunctionParameterTree functionParameterTree, Namespace<Type> data) {
        Type type = functionParameterTree.type().accept(this, data);
        declare(functionParameterTree.name(), type, data);
        return type;
    }

    @Override
    public Type visit(FieldTree fieldTree, Namespace<Type> data) {
        return fieldTree.type().accept(this, data);
    }

    @Override
    public Type visit(StructTree structTree, Namespace<Type> data) {
        for (FieldTree field : structTree.fields()) {
            field.accept(this, data);
        }
        return new StructType(structTree.name().name());
    }

    @Override
    public Type visit(FunctionTree functionTree, Namespace<Type> data) {
        this.returnType = functionTree.returnType().accept(this, data);
        expectSmall(this.returnType, functionTree.returnType());
        Namespace<Type> functionScope = new Namespace<>(data);
        for (FunctionParameterTree parameter : functionTree.parameters()) {
            parameter.accept(this, functionScope);
        }
        functionTree.body().accept(this, functionScope);
        return this.returnType;
    }

    @Override
    public Type visit(ProgramTree programTree, Namespace<Type> data) {
        for (StructTree struct : programTree.structs()) {
            this.structs.put(struct.name().name(), struct);
        }

        this.functions.put(KeywordType.PRINT.keyword(), new FunctionType(BasicType.INT, List.of(BasicType.INT)));
        this.functions.put(KeywordType.READ.keyword(), new FunctionType(BasicType.INT, List.of()));
        this.functions.put(KeywordType.FLUSH.keyword(), new FunctionType(BasicType.INT, List.of()));
        for (FunctionTree function : programTree.functions()) {
            String name = function.name().name().asString();
            List<Type> parameterTypes = new ArrayList<>();
            for (FunctionParameterTree parameter : function.parameters()) {
                parameterTypes.add(parameter.type().type());
            }
            FunctionType type = new FunctionType(function.returnType().type(), parameterTypes);
            if (this.functions.put(name, type) != null) {
                throw new SemanticException("Function already defined: " + name + " at " + function.name().span());
            }
        }
        if (!new FunctionType(BasicType.INT, List.of()).equals(this.functions.get("main"))) {
            throw new SemanticException("there must be a main function without parameters that returns int");
        }

        for (StructTree struct : programTree.structs()) {
            struct.accept(this, data);
        }
        for (FunctionTree function : programTree.functions()) {
            function.accept(this, data);
        }
        return BasicType.INT;
    }
}
