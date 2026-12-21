package edu.kit.kastel.vads.compiler;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// The stack must be aligned to 16 bytes at every call, no matter how many arguments are passed on the stack.
class StackAlignmentTest {
    private static final Path CHECKED_PUTCHAR = Path.of("src/test/resources/alignment.c");

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 6, 7, 8, 9})
    void test(int arguments, @TempDir Path directory) throws IOException, InterruptedException {
        String parameters = IntStream.range(0, arguments).mapToObj(i -> "int p" + i).collect(Collectors.joining(", "));
        String values = IntStream.range(0, arguments).mapToObj(String::valueOf).collect(Collectors.joining(", "));
        Path source = Files.writeString(directory.resolve("program.c"), """
            int f(%s) { print(1); int x = read(); print(x); return x + 1; }
            int main() { print(1); return f(%s); }
            """.formatted(parameters, values));
        Path binary = directory.resolve("program");
        assertEquals(0, Main.run(source, binary));
        assertEquals(0, execute("gcc", "-o", binary.toString(), binary + ".s", CHECKED_PUTCHAR.toString()));
        assertEquals(0, execute(binary.toString()), "the stack is not aligned");
    }

    private static int execute(String... command) throws IOException, InterruptedException {
        return new ProcessBuilder(command).redirectInput(Path.of("/dev/null").toFile()).start().waitFor();
    }
}
