package edu.kit.kastel.vads.compiler;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Compiles and executes all programs in `src/test/resources/programs`.
///
/// The first lines of a program describe what should happen:
/// - `// expect: ` followed by `parse error`, `semantic error`, `timeout`, `exit <code>` or the name of a signal
/// - `// input: ` followed by the standard input of the program (optional)
/// - `// output: ` followed by the expected standard output of the program (optional)
class CompilerTest {
    private static final Path PROGRAMS = Path.of("src/test/resources/programs");
    private static final int TIMEOUT_SECONDS = 10;
    private static final int EXPECTED_TIMEOUT_SECONDS = 1;

    static List<Path> programs() throws IOException {
        try (Stream<Path> files = Files.walk(PROGRAMS)) {
            return files.filter(file -> file.toString().endsWith(".c")).map(PROGRAMS::relativize).sorted().toList();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("programs")
    void test(Path program, @TempDir Path directory) throws IOException, InterruptedException {
        Path source = PROGRAMS.resolve(program);
        String expected = directive(source, "expect");
        Path binary = directory.resolve("program");

        int compilerExitCode = Main.run(source, binary);
        if (expected.endsWith("error")) {
            assertEquals(expected.equals("parse error") ? 42 : 7, compilerExitCode, "exit code of the compiler");
            return;
        }
        assertEquals(0, compilerExitCode, "exit code of the compiler");

        Path input = Files.writeString(directory.resolve("input"), directive(source, "input"));
        Path output = directory.resolve("output");
        Process process = new ProcessBuilder(binary.toString())
            .redirectInput(input.toFile())
            .redirectOutput(output.toFile())
            .start();
        try {
            if (expected.equals("timeout")) {
                assertFalse(process.waitFor(EXPECTED_TIMEOUT_SECONDS, TimeUnit.SECONDS), "should not terminate");
                return;
            }
            assertTrue(process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS), "should terminate");
        } finally {
            process.destroyForcibly();
        }
        assertEquals(expected, describe(process.exitValue()));
        assertEquals(directive(source, "output"), Files.readString(output), "output");
    }

    private static String directive(Path source, String name) throws IOException {
        String prefix = "// " + name + ": ";
        try (Stream<String> lines = Files.lines(source)) {
            return lines.takeWhile(line -> line.startsWith("// "))
                .filter(line -> line.startsWith(prefix))
                .map(line -> line.substring(prefix.length()))
                .findFirst()
                .orElse("");
        }
    }

    private static String describe(int exitCode) {
        return switch (exitCode) {
            case 128 + 6 -> "SIGABRT";
            case 128 + 8 -> "SIGFPE";
            case 128 + 11 -> "SIGSEGV";
            default -> "exit " + exitCode;
        };
    }
}
