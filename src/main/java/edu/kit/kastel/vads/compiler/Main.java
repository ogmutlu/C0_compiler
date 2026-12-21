package edu.kit.kastel.vads.compiler;

import edu.kit.kastel.vads.compiler.backend.aasm.CodeGenerator;
import edu.kit.kastel.vads.compiler.ir.IrGraph;
import edu.kit.kastel.vads.compiler.ir.MemoryLayout;
import edu.kit.kastel.vads.compiler.ir.SsaTranslation;
import edu.kit.kastel.vads.compiler.ir.optimize.LocalValueNumbering;
import edu.kit.kastel.vads.compiler.ir.util.YCompPrinter;
import edu.kit.kastel.vads.compiler.lexer.Lexer;
import edu.kit.kastel.vads.compiler.parser.ParseException;
import edu.kit.kastel.vads.compiler.parser.Parser;
import edu.kit.kastel.vads.compiler.parser.TokenSource;
import edu.kit.kastel.vads.compiler.parser.ast.ExpressionTree;
import edu.kit.kastel.vads.compiler.parser.ast.FunctionTree;
import edu.kit.kastel.vads.compiler.parser.ast.ProgramTree;
import edu.kit.kastel.vads.compiler.parser.type.Type;
import edu.kit.kastel.vads.compiler.semantic.SemanticAnalysis;
import edu.kit.kastel.vads.compiler.semantic.SemanticException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    private static final int SUCCESS = 0;
    private static final int FAILURE = 1;
    private static final int INVALID_ARGUMENTS = 3;
    private static final int SEMANTIC_ERROR = 7;
    private static final int PARSE_ERROR = 42;

    /// The compiler is recursive in many places, large programs need far more than the default stack size
    private static final long STACK_SIZE = 1L << 30;

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Invalid arguments: Expected one input file and one output file");
            System.exit(INVALID_ARGUMENTS);
        }
        System.exit(run(Path.of(args[0]), Path.of(args[1])));
    }

    /// {@return the exit code of the compiler}
    static int run(Path input, Path output) {
        int[] exitCode = {FAILURE};
        Thread thread = new Thread(null, () -> exitCode[0] = compile(input, output), "compiler", STACK_SIZE);
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
        return exitCode[0];
    }

    private static int compile(Path input, Path output) {
        try {
            ProgramTree program = lexAndParse(input);
            Map<ExpressionTree, Type> types = new SemanticAnalysis(program).analyze();
            MemoryLayout layout = new MemoryLayout(program);

            List<IrGraph> graphs = new ArrayList<>();
            for (FunctionTree function : program.functions()) {
                graphs.add(new SsaTranslation(function, new LocalValueNumbering(), types, layout).translate());
            }

            if ("vcg".equals(System.getenv("DUMP_GRAPHS")) || "vcg".equals(System.getProperty("dumpGraphs"))) {
                Path tmp = output.toAbsolutePath().resolveSibling("graphs");
                Files.createDirectories(tmp);
                for (IrGraph graph : graphs) {
                    dumpGraph(graph, tmp, "before-codegen");
                }
            }

            String assembly = new CodeGenerator().generateCode(graphs);
            Path asmFile = output.resolveSibling(output.getFileName() + ".s");
            Files.writeString(asmFile, assembly);
            compileAssembly(asmFile, output);
            return SUCCESS;
        } catch (ParseException e) {
            System.err.println("Parsing failed: " + e.getMessage());
            return PARSE_ERROR;
        } catch (SemanticException e) {
            System.err.println("Semantic analysis failed: " + e.getMessage());
            return SEMANTIC_ERROR;
        } catch (IOException e) {
            System.err.println("Compilation failed: " + e);
            return FAILURE;
        }
    }

    private static ProgramTree lexAndParse(Path input) throws IOException {
        // source code is ASCII only, using an encoding that accepts all bytes lets the lexer handle anything else
        Lexer lexer = Lexer.forString(Files.readString(input, StandardCharsets.ISO_8859_1));
        return new Parser(new TokenSource(lexer)).parseProgram();
    }

    private static void dumpGraph(IrGraph graph, Path path, String key) throws IOException {
        Files.writeString(
            path.resolve(graph.name() + "-" + key + ".vcg"),
            YCompPrinter.print(graph)
        );
    }

    public static void compileAssembly(Path asmFile, Path outputFile) throws IOException {
        // Compile assembly file
        ProcessBuilder pb = new ProcessBuilder("gcc", "-o", outputFile.toString(), asmFile.toString());
        pb.inheritIO();
        Process p = pb.start();
        try {
            int exitCode = p.waitFor();
            if (exitCode != 0) {
                throw new IOException("GCC failed with exit code " + exitCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("GCC interrupted", e);
        }
    }
}
