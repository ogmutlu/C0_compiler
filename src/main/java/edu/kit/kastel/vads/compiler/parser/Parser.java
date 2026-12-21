package edu.kit.kastel.vads.compiler.parser;

import edu.kit.kastel.vads.compiler.lexer.Identifier;
import edu.kit.kastel.vads.compiler.lexer.Keyword;
import edu.kit.kastel.vads.compiler.lexer.KeywordType;
import edu.kit.kastel.vads.compiler.lexer.NumberLiteral;
import edu.kit.kastel.vads.compiler.lexer.Operator;
import edu.kit.kastel.vads.compiler.lexer.Operator.OperatorType;
import edu.kit.kastel.vads.compiler.lexer.Separator;
import edu.kit.kastel.vads.compiler.lexer.Separator.SeparatorType;
import edu.kit.kastel.vads.compiler.Position;
import edu.kit.kastel.vads.compiler.Span;
import edu.kit.kastel.vads.compiler.lexer.Token;
import edu.kit.kastel.vads.compiler.parser.ast.AllocArrayTree;
import edu.kit.kastel.vads.compiler.parser.ast.AllocTree;
import edu.kit.kastel.vads.compiler.parser.ast.ArrayAccessTree;
import edu.kit.kastel.vads.compiler.parser.ast.DereferenceTree;
import edu.kit.kastel.vads.compiler.parser.ast.FieldAccessTree;
import edu.kit.kastel.vads.compiler.parser.ast.FieldTree;
import edu.kit.kastel.vads.compiler.parser.ast.NullTree;
import edu.kit.kastel.vads.compiler.parser.ast.StructTree;
import edu.kit.kastel.vads.compiler.parser.ast.AssignmentTree;
import edu.kit.kastel.vads.compiler.parser.ast.BinaryOperationTree;
import edu.kit.kastel.vads.compiler.parser.ast.BlockTree;
import edu.kit.kastel.vads.compiler.parser.ast.DeclarationTree;
import edu.kit.kastel.vads.compiler.parser.ast.ExpressionTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionTree;
import edu.kit.kastel.vads.compiler.parser.ast.IdentExpressionTree;
import edu.kit.kastel.vads.compiler.parser.ast.LValueIdentTree;
import edu.kit.kastel.vads.compiler.parser.ast.LValueTree;
import edu.kit.kastel.vads.compiler.parser.ast.LiteralTree;
import edu.kit.kastel.vads.compiler.parser.ast.NameTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.ast.ReturnTree;
import edu.kit.kastel.vads.compiler.parser.ast.StatementTree;
import edu.kit.kastel.vads.compiler.parser.ast.TypeTree;
import edu.kit.kastel.vads.compiler.parser.ast.UnaryOperationTree;
import edu.kit.kastel.vads.compiler.parser.symbol.Name;
import edu.kit.kastel.vads.compiler.parser.type.ArrayType;
import edu.kit.kastel.vads.compiler.parser.type.BasicType;
import edu.kit.kastel.vads.compiler.parser.type.PointerType;
import edu.kit.kastel.vads.compiler.parser.type.StructType;
import edu.kit.kastel.vads.compiler.parser.type.Type;
import edu.kit.kastel.vads.compiler.parser.ast.BooleanLiteralTree;
import edu.kit.kastel.vads.compiler.parser.ast.IfTree;
import edu.kit.kastel.vads.compiler.parser.ast.WhileTree;
import edu.kit.kastel.vads.compiler.parser.ast.ForTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionCallTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionParameterTree;
import edu.kit.kastel.vads.compiler.parser.ast.BreakTree;
import edu.kit.kastel.vads.compiler.parser.ast.ContinueTree;
import edu.kit.kastel.vads.compiler.parser.ast.TernaryTree;
import edu.kit.kastel.vads.compiler.parser.ast.NoOpTree;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final TokenSource tokenSource;

    public Parser(TokenSource tokenSource) {
        this.tokenSource = tokenSource;
    }

    public ProgramTree parseProgram() {
        List<StructTree> structs = new ArrayList<>();
        List<FunctionTree> functions = new ArrayList<>();
        Position start = new Position.SimplePosition(0, 0);
        Span span = new Span.SimpleSpan(start, start);
        while (this.tokenSource.hasMore()) {
            if (isStructDefinition()) {
                structs.add(parseStruct());
                span = span.merge(structs.getLast().span());
            } else {
                functions.add(parseFunction());
                span = span.merge(functions.getLast().span());
            }
        }
        return new ProgramTree(structs, functions, span);
    }

    private boolean isStructDefinition() {
        return this.tokenSource.peek().isKeyword(KeywordType.STRUCT)
            && this.tokenSource.peek(2).isSeparator(SeparatorType.BRACE_OPEN);
    }

    private StructTree parseStruct() {
        Keyword struct = this.tokenSource.expectKeyword(KeywordType.STRUCT);
        Identifier ident = this.tokenSource.expectIdentifier();
        this.tokenSource.expectSeparator(SeparatorType.BRACE_OPEN);
        List<FieldTree> fields = new ArrayList<>();
        while (!this.tokenSource.peek().isSeparator(SeparatorType.BRACE_CLOSE)) {
            TypeTree type = parseType();
            fields.add(new FieldTree(type, name(this.tokenSource.expectIdentifier())));
            this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        }
        this.tokenSource.expectSeparator(SeparatorType.BRACE_CLOSE);
        Separator end = this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        return new StructTree(name(ident), fields, struct.span().merge(end.span()));
    }

    private FunctionTree parseFunction() {
        TypeTree type = parseType();
        NameTree name = functionName(this.tokenSource.expectIdentifier());
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        List<FunctionParameterTree> parameters = new ArrayList<>();
        if (this.tokenSource.peek().isSeparator(SeparatorType.PAREN_CLOSE)) {
            this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
            parameters = List.of();
        } else {
            parameters = parseParamsFollow();
        }
        BlockTree body = parseBlock();
        return new FunctionTree(type, name, parameters, body);
    }

    private boolean isType() {
        return this.tokenSource.peek().isKeyword(KeywordType.INT)
            || this.tokenSource.peek().isKeyword(KeywordType.BOOL)
            || this.tokenSource.peek().isKeyword(KeywordType.STRUCT);
    }

    private TypeTree parseType() {
        if (!isType()) {
            throw new ParseException("expected type but got " + this.tokenSource.peek());
        }
        Token token = this.tokenSource.consume();
        Span span = token.span();
        Type type;
        if (token.isKeyword(KeywordType.INT)) {
            type = BasicType.INT;
        } else if (token.isKeyword(KeywordType.BOOL)) {
            type = BasicType.BOOL;
        } else {
            Identifier ident = this.tokenSource.expectIdentifier();
            type = new StructType(Name.forIdentifier(ident));
            span = span.merge(ident.span());
        }
        while (true) {
            if (this.tokenSource.peek().isOperator(OperatorType.MUL)) {
                span = span.merge(this.tokenSource.consume().span());
                type = new PointerType(type);
            } else if (this.tokenSource.peek().isSeparator(SeparatorType.BRACKET_OPEN)) {
                this.tokenSource.consume();
                span = span.merge(this.tokenSource.expectSeparator(SeparatorType.BRACKET_CLOSE).span());
                type = new ArrayType(type);
            } else {
                return new TypeTree(type, span);
            }
        }
    }

    private FunctionParameterTree parseFunctionParameter() {
        TypeTree type = parseType();
        Identifier ident = this.tokenSource.expectIdentifier();
        return new FunctionParameterTree(type, name(ident));
    }

    private List<FunctionParameterTree> parseParamsFollow() {
        List<FunctionParameterTree> parameters = new ArrayList<>();
        while (true) {
            parameters.add(parseFunctionParameter());
            if (this.tokenSource.peek().isSeparator(SeparatorType.COMMA)) {
                this.tokenSource.expectSeparator(SeparatorType.COMMA);
            } else {
                this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
                break;
            }
        }
        return parameters;
    }

    private BlockTree parseBlock() {
        Separator bodyOpen = this.tokenSource.expectSeparator(SeparatorType.BRACE_OPEN);
        List<StatementTree> statements = new ArrayList<>();
        while (!(this.tokenSource.peek().isSeparator(SeparatorType.BRACE_CLOSE))) {
            statements.add(parseStatement());
        }
        Separator bodyClose = this.tokenSource.expectSeparator(SeparatorType.BRACE_CLOSE);
        return new BlockTree(statements, bodyOpen.span().merge(bodyClose.span()));
    }

    private StatementTree parseStatement() {
        StatementTree statement;
        if (this.tokenSource.peek().isKeyword(KeywordType.IF)) {
            statement = parseIf();
        } else if (this.tokenSource.peek().isKeyword(KeywordType.WHILE)) {
            statement = parseWhile();
        } else if (this.tokenSource.peek().isKeyword(KeywordType.FOR)) {
            statement = parseFor();
        } else if (this.tokenSource.peek().isKeyword(KeywordType.BREAK)) {
            statement = parseBreak();
            this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        } else if (this.tokenSource.peek().isKeyword(KeywordType.CONTINUE)) {
            statement = parseContinue();
            this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        } else if (this.tokenSource.peek().isKeyword(KeywordType.RETURN)) {
            statement = parseReturn();
            this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        } else if (this.tokenSource.peek().isSeparator(SeparatorType.BRACE_OPEN)) {
            statement = parseBlock();
        } else {
            statement = parseSimple();
            this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        }
        return statement;
    }

    private StatementTree parseDeclaration() {
        TypeTree type = parseType();
        Identifier ident = this.tokenSource.expectIdentifier();
        ExpressionTree expr = null;
        if (this.tokenSource.peek().isOperator(OperatorType.ASSIGN)) {
            this.tokenSource.expectOperator(OperatorType.ASSIGN);
            expr = parseExpression();
        }
        return new DeclarationTree(type, name(ident), expr);
    }

    private StatementTree parseSimple() {
        if (isType()) {
            return parseDeclaration();
        }
        if (this.tokenSource.peek() instanceof Keyword(var type, _)) {
            return switch (type) {
                case PRINT, READ, FLUSH -> parseBuiltinCall();
                case ALLOC -> parseAlloc();
                case ALLOC_ARRAY -> parseAllocArray();
                default -> throw new ParseException("expected statement but got " + this.tokenSource.peek());
            };
        }
        if (this.tokenSource.peek() instanceof Identifier ident
            && this.tokenSource.peek(1).isSeparator(SeparatorType.PAREN_OPEN)) {
            this.tokenSource.consume();
            return parseFunctionCall(ident);
        }
        LValueTree lValue = parseLValue();
        Operator assignmentOperator = parseAssignmentOperator();
        ExpressionTree expression = parseExpression();
        return new AssignmentTree(lValue, assignmentOperator, expression);
    }

    private FunctionCallTree parseBuiltinCall() {
        Token token = this.tokenSource.consume();
        return parseFunctionCall(new Identifier(token.asString(), token.span()));
    }

    private AllocTree parseAlloc() {
        Keyword alloc = this.tokenSource.expectKeyword(KeywordType.ALLOC);
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        TypeTree type = parseType();
        Separator end = this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
        return new AllocTree(type, alloc.span().merge(end.span()));
    }

    private AllocArrayTree parseAllocArray() {
        Keyword alloc = this.tokenSource.expectKeyword(KeywordType.ALLOC_ARRAY);
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        TypeTree type = parseType();
        this.tokenSource.expectSeparator(SeparatorType.COMMA);
        ExpressionTree length = parseExpression();
        Separator end = this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
        return new AllocArrayTree(type, length, alloc.span().merge(end.span()));
    }

    private FunctionCallTree parseFunctionCall(Identifier ident) {
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        List<ExpressionTree> arguments = List.of();
        if (!this.tokenSource.peek().isSeparator(SeparatorType.PAREN_CLOSE)) {
            arguments = parseArgumentsFollow();
        }
        Separator end = this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
        return new FunctionCallTree(functionName(ident), arguments, ident.span().merge(end.span()));
    }

    private List<ExpressionTree> parseArgumentsFollow() {
        List<ExpressionTree> arguments = new ArrayList<>();
        while (true) {
            arguments.add(parseExpression());
            if (this.tokenSource.peek().isSeparator(SeparatorType.COMMA)) {
                this.tokenSource.expectSeparator(SeparatorType.COMMA);
            } else {
                break;
            }
        }
        return arguments;
    }

    private Operator parseAssignmentOperator() {
        if (this.tokenSource.peek() instanceof Operator op) {
            return switch (op.type()) {
                case ASSIGN, ASSIGN_DIV, ASSIGN_MINUS, ASSIGN_MOD, ASSIGN_MUL, ASSIGN_PLUS,
                     ASSIGN_AND, ASSIGN_OR, ASSIGN_XOR, ASSIGN_SHL, ASSIGN_SHR -> {
                    this.tokenSource.consume();
                    yield op;
                }
                default -> throw new ParseException("expected assignment but got " + op.type());
            };
        }
        throw new ParseException("expected assignment but got " + this.tokenSource.peek());
    }

    private LValueTree parseLValue() {
        return switch (parseLValueExpression()) {
            case IdentExpressionTree(var name) -> new LValueIdentTree(name);
            case DereferenceTree dereference -> dereference;
            case FieldAccessTree fieldAccess -> fieldAccess;
            case ArrayAccessTree arrayAccess -> arrayAccess;
            case ExpressionTree expression -> throw new ParseException("not an lvalue " + expression);
        };
    }

    private ExpressionTree parseLValueExpression() {
        return parseAccesses(parseLValuePrimary());
    }

    private ExpressionTree parseLValuePrimary() {
        if (this.tokenSource.peek().isOperator(OperatorType.MUL)) {
            Span span = this.tokenSource.consume().span();
            ExpressionTree pointer = parseLValuePrimary();
            return new DereferenceTree(pointer, span.merge(pointer.span()));
        }
        if (this.tokenSource.peek().isSeparator(SeparatorType.PAREN_OPEN)) {
            this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
            ExpressionTree inner = parseLValueExpression();
            this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
            return inner;
        }
        return new IdentExpressionTree(name(this.tokenSource.expectIdentifier()));
    }

    private ExpressionTree parseAccesses(ExpressionTree expression) {
        while (true) {
            if (this.tokenSource.peek().isSeparator(SeparatorType.BRACKET_OPEN)) {
                this.tokenSource.consume();
                ExpressionTree index = parseExpression();
                Separator end = this.tokenSource.expectSeparator(SeparatorType.BRACKET_CLOSE);
                expression = new ArrayAccessTree(expression, index, expression.span().merge(end.span()));
            } else if (this.tokenSource.peek().isOperator(OperatorType.DOT)) {
                this.tokenSource.consume();
                expression = new FieldAccessTree(expression, name(this.tokenSource.expectIdentifier()));
            } else if (this.tokenSource.peek().isOperator(OperatorType.ARROW)) {
                // a->b is just (*a).b
                Span span = expression.span().merge(this.tokenSource.consume().span());
                NameTree field = name(this.tokenSource.expectIdentifier());
                expression = new FieldAccessTree(new DereferenceTree(expression, span), field);
            } else {
                return expression;
            }
        }
    }

    private StatementTree parseReturn() {
        Keyword ret = this.tokenSource.expectKeyword(KeywordType.RETURN);
        ExpressionTree expression = parseExpression();
        return new ReturnTree(expression, ret.span().start());
    }

    private ExpressionTree parseExpression() {

        return parseTernary();
    }

    private ExpressionTree parseTernary() {
        ExpressionTree condition = parseLogicalOr();
        
        // Check for ternary operator
        if (this.tokenSource.peek().isOperator(OperatorType.QUESTION)) {
            this.tokenSource.consume(); // consume '?'
            ExpressionTree trueExpr = parseExpression();
            this.tokenSource.expectOperator(OperatorType.COLON);
            ExpressionTree falseExpr = parseExpression();
            return new TernaryTree(condition, trueExpr, falseExpr, condition.span().merge(falseExpr.span()));
        }
        
        return condition;
    }

    private ExpressionTree parseLogicalOr() {
        ExpressionTree lhs = parseLogicalAnd();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.LOGICAL_OR)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseLogicalAnd(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseLogicalAnd() {
        ExpressionTree lhs = parseBitwiseOr();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.LOGICAL_AND)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseBitwiseOr(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseBitwiseOr() {
        ExpressionTree lhs = parseBitwiseXOr();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.BITWISE_OR)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseBitwiseXOr(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseBitwiseXOr() {
        ExpressionTree lhs = parseBitwiseAnd();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.BITWISE_XOR)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseBitwiseAnd(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseBitwiseAnd() {
        ExpressionTree lhs = parseEquality();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.BITWISE_AND)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseEquality(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseEquality() {
        ExpressionTree lhs = parseComparison();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.EQ || type == OperatorType.NE)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseComparison(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseComparison() {
        ExpressionTree lhs = parseShift();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.LT || type == OperatorType.LE || type == OperatorType.GT || type == OperatorType.GE)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseShift(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseShift() {
        ExpressionTree expression = parseAdditive();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.SHL || type == OperatorType.SHR)) {
                this.tokenSource.consume();
                expression = new BinaryOperationTree(expression, parseAdditive(), type);
            } else {
                return expression;
            }
        }
    }

    private ExpressionTree parseAdditive() {
        ExpressionTree lhs = parseTerm();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.PLUS || type == OperatorType.MINUS)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseTerm(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseTerm() {
        ExpressionTree lhs = parseFactor();
        while (true) {
            if (this.tokenSource.peek() instanceof Operator(var type, _)
                && (type == OperatorType.MUL || type == OperatorType.DIV || type == OperatorType.MOD)) {
                this.tokenSource.consume();
                lhs = new BinaryOperationTree(lhs, parseFactor(), type);
            } else {
                return lhs;
            }
        }
    }

    private ExpressionTree parseFactor() {
        return switch (this.tokenSource.peek()) {
            case Operator(var type, _) when type == OperatorType.MINUS -> {
                Span span = this.tokenSource.consume().span();
                yield new UnaryOperationTree(parseFactor(), OperatorType.MINUS, span);
            }
            case Operator(var type, _) when type == OperatorType.BITWISE_NOT -> {
                Span span = this.tokenSource.consume().span();
                yield new UnaryOperationTree(parseFactor(), OperatorType.BITWISE_NOT, span);
            }
            case Operator(var type, _) when type == OperatorType.LOGICAL_NOT -> {
                Span span = this.tokenSource.consume().span();
                yield new UnaryOperationTree(parseFactor(), OperatorType.LOGICAL_NOT, span);
            }
            default -> parseAccesses(parsePrimary());
        };
    }

    private ExpressionTree parsePrimary() {
        return switch (this.tokenSource.peek()) {
            case Separator(var type, _) when type == SeparatorType.PAREN_OPEN -> {
                this.tokenSource.consume();
                ExpressionTree expression = parseExpression();
                this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
                yield expression;
            }
            // dereferencing binds stronger than any other operator, including accesses
            case Operator(var type, _) when type == OperatorType.MUL -> {
                Span span = this.tokenSource.consume().span();
                ExpressionTree pointer = parseDereferenced();
                yield new DereferenceTree(pointer, span.merge(pointer.span()));
            }
            case Identifier ident -> {
                this.tokenSource.consume();
                if (this.tokenSource.peek().isSeparator(SeparatorType.PAREN_OPEN)) {
                    yield parseFunctionCall(ident);
                }
                yield new IdentExpressionTree(name(ident));
            }
            case NumberLiteral(String value, int base, Span span) -> {
                this.tokenSource.consume();
                yield new LiteralTree(value, base, span);
            }
            case Keyword(var type, Span span) when type == KeywordType.TRUE -> {
                this.tokenSource.consume();
                yield new BooleanLiteralTree(true, span);
            }
            case Keyword(var type, Span span) when type == KeywordType.FALSE -> {
                this.tokenSource.consume();
                yield new BooleanLiteralTree(false, span);
            }
            case Keyword(var type, Span span) when type == KeywordType.NULL -> {
                this.tokenSource.consume();
                yield new NullTree(span);
            }
            case Keyword(var type, _) when type == KeywordType.PRINT
                || type == KeywordType.READ
                || type == KeywordType.FLUSH -> parseBuiltinCall();
            case Keyword(var type, _) when type == KeywordType.ALLOC -> parseAlloc();
            case Keyword(var type, _) when type == KeywordType.ALLOC_ARRAY -> parseAllocArray();
            case Token t -> throw new ParseException("invalid factor " + t);
        };
    }

    private ExpressionTree parseDereferenced() {
        if (this.tokenSource.peek() instanceof Operator(var type, _) && type != OperatorType.MUL) {
            return parseFactor();
        }
        return parsePrimary();
    }

    private StatementTree parseIf() {
        Keyword ifKeyword = this.tokenSource.expectKeyword(KeywordType.IF);
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        ExpressionTree condition = parseExpression();
        this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
        
        // Parse then branch - can be either a block or a single statement
        StatementTree thenBranch;
        if (this.tokenSource.peek().isSeparator(SeparatorType.BRACE_OPEN)) {
            thenBranch = parseBlock();
        } else {
            thenBranch = parseStatement();
        }
        
        // Parse else branch if it exists - can be either a block or a single statement
        StatementTree elseBranch = null;
        if (this.tokenSource.peek().isKeyword(KeywordType.ELSE)) {
            this.tokenSource.expectKeyword(KeywordType.ELSE);
            if (this.tokenSource.peek().isSeparator(SeparatorType.BRACE_OPEN)) {
                elseBranch = parseBlock();
            } else {
                elseBranch = parseStatement();
            }
        }
        
        return new IfTree(condition, thenBranch, elseBranch, ifKeyword.span());
    }

    private StatementTree parseWhile() {
        Keyword whileKeyword = this.tokenSource.expectKeyword(KeywordType.WHILE);
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        ExpressionTree condition = parseExpression();
        this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
        
        // Parse body - can be either a block or a single statement
        StatementTree body;
        if (this.tokenSource.peek().isSeparator(SeparatorType.BRACE_OPEN)) {
            body = parseBlock();
        } else {
            body = parseStatement();
        }
        
        return new WhileTree(condition, body, whileKeyword.span());
    }

    private StatementTree parseFor() {
        Keyword forKeyword = this.tokenSource.expectKeyword(KeywordType.FOR);
        this.tokenSource.expectSeparator(SeparatorType.PAREN_OPEN);
        
        // Parse initializer - can be empty, a declaration, or a simple statement
        StatementTree initializer;
        if (this.tokenSource.peek().isSeparator(SeparatorType.SEMICOLON)) {
            initializer = new NoOpTree(forKeyword.span());
        } else {
            initializer = parseSimple();
        }
        this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        
        // Parse condition
        ExpressionTree condition = parseExpression();
        this.tokenSource.expectSeparator(SeparatorType.SEMICOLON);
        
        // Parse increment
        StatementTree increment;
        if (this.tokenSource.peek().isSeparator(SeparatorType.PAREN_CLOSE)) {
            increment = new NoOpTree(forKeyword.span());
        } else {
            increment = parseSimple();
        }
        this.tokenSource.expectSeparator(SeparatorType.PAREN_CLOSE);
        
        // Parse body - can be either a block or a single statement
        StatementTree body;
        if (this.tokenSource.peek().isSeparator(SeparatorType.BRACE_OPEN)) {
            body = parseBlock();
        } else {
            body = parseStatement();
        }
        
        return new ForTree(initializer, condition, increment, body, forKeyword.span());
    }

    private StatementTree parseBreak() {
        Keyword breakKeyword = this.tokenSource.expectKeyword(KeywordType.BREAK);
        return new BreakTree(breakKeyword.span());
    }

    private StatementTree parseContinue() {
        Keyword continueKeyword = this.tokenSource.expectKeyword(KeywordType.CONTINUE);
        return new ContinueTree(continueKeyword.span());
    }

    private static NameTree name(Identifier ident) {
        return new NameTree(Name.forIdentifier(ident), ident.span());
    }

    private static NameTree functionName(Identifier ident) {
        return new NameTree(Name.forFuncIdentifier(ident), ident.span());
    }
}
