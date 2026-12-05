package io.github.enchf.aoc.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class NewCommandTest {
    @TempDir Path project;

    private int execute(String... args) {
        var factory = new CommandLine.IFactory() {
            @Override
            public <K> K create(Class<K> type) throws Exception {
                return type == NewCommand.class ? type.cast(new NewCommand(project))
                        : CommandLine.defaultFactory().create(type);
            }
        };
        return new CommandLine(new AocCli(), factory).execute(args);
    }

    @ParameterizedTest
    @CsvSource({"Java,java,java", "scala,scala,scala", "KOTLIN,kotlin,kt", "groovy,groovy,groovy"})
    void generatesFromBundledTemplateInAnEmptyProject(String language, String folder, String extension)
            throws Exception {
        assertEquals(0, execute("new", "2026", "08", language, "--package", "demo.solutions"));
        Path source = project.resolve("src/main/" + folder + "/demo/solutions/y2026/Day08." + extension);
        String code = Files.readString(source);
        assertTrue(code.contains("package demo.solutions.y2026"));
        assertTrue(code.contains("class Day08"));
        assertTrue(code.contains("@AdventProblem(edition = 2026, day = 8)"));
        assertFalse(code.contains("{{"));
        Path inputs = project.resolve("src/main/resources/aoc/2026/day-08");
        assertEquals("", Files.readString(inputs.resolve("input.txt")));
        assertEquals("", Files.readString(inputs.resolve("samples/01.txt")));
    }

    @Test
    void keepsExistingInputsAndPreventsDuplicateSourcesAcrossLanguages() throws Exception {
        Path inputs = project.resolve("src/main/resources/aoc/2026/day-01");
        Files.createDirectories(inputs.resolve("samples"));
        Files.writeString(inputs.resolve("input.txt"), "official");
        Files.writeString(inputs.resolve("samples/01.txt"), "example");
        assertEquals(0, execute("--package", "demo", "new", "2026", "1", "java"));
        Path source = project.resolve("src/main/java/demo/y2026/Day01.java");
        Files.writeString(source, "user code");
        assertEquals(1, execute("--package", "demo", "new", "2026", "1", "kotlin"));
        assertEquals("user code", Files.readString(source));
        assertFalse(Files.exists(project.resolve("src/main/kotlin")));
        assertEquals("official", Files.readString(inputs.resolve("input.txt")));
        assertEquals("example", Files.readString(inputs.resolve("samples/01.txt")));
    }

    @Test
    void rejectsExistingClasspathSolverAndInvalidArguments() {
        assertEquals(1, execute("new", "2025", "1", "java", "--package", "example.puzzles"));
        assertEquals(2, execute("new", "2026", "26", "java", "--package", "demo"));
        assertEquals(2, execute("new", "2026", "1", "python", "--package", "demo"));
        assertEquals(2, execute("new", "2026", "1", "java", "--package", "../demo"));
        assertFalse(Files.exists(project.resolve("src")));
    }
}
