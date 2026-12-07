package io.github.enchf.aoc.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionTest {
    @TempDir Path project;
    final StringWriter out = new StringWriter();
    final StringWriter err = new StringWriter();
    private static final String FILE = "src/main/resources/aoc/2025/day-01/description.md";

    private int execute(String... args) {
        out.getBuffer().setLength(0);
        err.getBuffer().setLength(0);
        return new CommandLine(new AocCli(project.resolve("aoc.properties"), null))
                .setOut(new PrintWriter(out, true)).setErr(new PrintWriter(err, true)).execute(args);
    }

    private void write(String markdown) throws IOException {
        Path file = project.resolve(FILE);
        Files.createDirectories(file.getParent());
        Files.writeString(file, markdown);
    }

    @Test
    void showsVerbatimMarkdownWithoutASolverOrPackage() throws IOException {
        String markdown = "# Día uno\r\n\r\n  * αβ";
        write(markdown);
        assertEquals(0, execute("show", "2025", "1"));
        assertEquals(markdown, out.toString());
        assertEquals("", err.toString());
        assertEquals(2, execute("show", "2025", "26"));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void missingOrBlankDescriptionIsAnErrorForShowButOnlyAWarningForRun(boolean blank) throws IOException {
        if (blank) {
            write(" \t\r\n");
        }
        assertEquals(1, execute("show", "2025", "1"));
        assertTrue(err.toString().contains(project.resolve(FILE).toString()));
        assertEquals("", out.toString());

        assertEquals(0, execute("--package", "example.puzzles", "run", "2025", "1", "--show-description"));
        assertTrue(err.toString().contains("Warning"));
        assertTrue(err.toString().contains(project.resolve(FILE).toString()));
        assertTrue(out.toString().contains("one-official"));

        assertEquals(1, execute("--package", "example.failing", "run", "2025", "1", "--show-description"));
        assertTrue(err.toString().contains("solver failed"));
        assertTrue(err.toString().contains("description.md"));
    }

    @Test
    void printsOnceBeforeBothPartsAndOnlyWhenRequested() throws IOException {
        String markdown = "# Partes";
        write(markdown);
        assertEquals(0, execute("--package", "example.puzzles", "run", "2025", "--show-description"));
        assertTrue(out.toString().startsWith(markdown + System.lineSeparator() + "[java] 2025/01"));
        assertEquals(out.toString().indexOf(markdown), out.toString().lastIndexOf(markdown));
        assertTrue(out.toString().contains("two-official"));
        assertEquals(0, execute("--package", "example.puzzles", "run", "2025"));
        assertFalse(out.toString().contains(markdown));
        assertEquals("", err.toString());
    }

    @Test
    void printsEachEditionDayJustBeforeItsOwnResults() throws IOException {
        write("# First");
        Path second = project.resolve("src/main/resources/aoc/2025/day-02/description.md");
        Files.createDirectories(second.getParent());
        Files.writeString(second, "# Second\n");
        assertEquals(0, execute("--package", "example.puzzles", "run", "2025", "--show-description"));
        String output = out.toString();
        assertTrue(output.startsWith("# First" + System.lineSeparator()));
        assertTrue(output.indexOf("two-official") < output.indexOf("# Second"));
        assertTrue(output.contains("# Second\n[java] 2025/02 official part 1: one-second day"));
        assertEquals("", err.toString());

        assertEquals(0, execute("--package", "example.puzzles", "run", "2025", "2", "--show-description"));
        assertTrue(out.toString().startsWith("# Second\n"));
        assertFalse(out.toString().contains("# First"));
    }

    @Test
    void showsTheSelectedDaysDescriptionEvenWhenItsInputCannotBeLoaded() throws IOException {
        write("# No sample two\n");
        assertEquals(1, execute("--package", "example.puzzles", "run", "2025", "--sample", "2", "--show-description"));
        assertEquals("# No sample two\n", out.toString());
        assertTrue(err.toString().contains("02.txt"));
    }
}
