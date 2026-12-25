# C0 Compiler

A compiler for a subset of [C0](https://c0.cs.cmu.edu/), a small and safe variant of C, written in Java. It supports
integers, booleans, control flow, functions, pointers, arrays, and structs on the heap, and generates x86-64
assembly that follows the System V calling convention. Programs are type-checked, translated to an SSA-based
intermediate representation, and compiled with a register allocator that colors the interference graph and moves
values to the stack when registers run out. Invalid array accesses stop the program instead of reading or writing
the wrong memory.

I wrote it for a compiler course at KIT, based on the course's starter code, which provided the initial lexer,
parser, semantic analysis, and SSA translation for a small part of the language.

## Usage

You need Linux on x86-64, GCC, and a Java version that can run Gradle 8.14. Gradle downloads Java 24 if it is missing.

```sh
./build.sh
./run.sh program.c program
./program
```

This also writes the generated assembly to `program.s`. Set `DUMP_GRAPHS=vcg` to save the intermediate
representation in `graphs/`, which you can view with [yComp](https://pp.ipd.kit.edu/firm/yComp.html).

## Tests

`./gradlew test` compiles and runs the programs in `src/test/resources/programs`, grouped by the lab that introduced
the tested feature. The first lines of a program describe what should happen:

```c
// expect: exit 5
// input: hello
// output: hello
```

`expect` is one of `parse error`, `semantic error`, `timeout`, `exit <code>`, `SIGFPE`, `SIGSEGV` or `SIGABRT`.
`input` and `output` are optional. To add a test, just add another file.
