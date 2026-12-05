package io.github.enchf.aoc.cli;

import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

class AocCliTest {
    private final StringWriter out = new StringWriter();
    private final StringWriter err = new StringWriter();

    private int execute(String... args) {
        return new CommandLine(new AocCli())
                .setOut(new PrintWriter(out, true))
                .setErr(new PrintWriter(err, true))
                .execute(args);
    }

    @Test
    void listsSolversFromTheConsumerPackage() {
        assertEquals(0, execute("list", "--package", "example.puzzles"));
        assertTrue(out.toString().contains("2025/01"));
        assertTrue(out.toString().contains("example.puzzles.Day01"));
    }

    @Test
    void runsEveryImplementedPartOnOfficialInputForAnEdition() {
        assertEquals(0, execute("--package", "example.puzzles", "run", "2025"));
        assertTrue(out.toString().contains("one-official"));
        assertTrue(out.toString().contains("two-official"));
    }

    @Test
    void runsOnlyTheRequestedPartOnTheSelectedSample() {
        assertEquals(0, execute("run", "2025", "1", "--package", "example.puzzles",
                "--part", "2", "--sample", "1"));
        assertTrue(out.toString().contains("two-example"));
        assertFalse(out.toString().contains("one-"));
    }

    @Test
    void reportsMissingInputs() {
        assertEquals(1, execute("--package", "example.puzzles", "run", "2025", "1", "--sample", "2"));
        assertTrue(err.toString().contains("02.txt"));
    }

    @Test
    void rejectsInvalidSelectionsAsUsageErrors() {
        assertEquals(2, execute("run", "2025", "26", "--package", "example.puzzles"));
        assertTrue(err.toString().contains("Day"));
        assertEquals(2, execute("run", "2025", "--part", "3", "--package", "example.puzzles"));
        assertEquals(2, execute("run", "2025", "--sample", "0", "--package", "example.puzzles"));
    }

    @Test
    void listsAnEmptyPackageAndRejectsABlankPackage() {
        assertEquals(0, execute("--package", "example.empty", "list"));
        assertTrue(out.toString().contains("No solvers found"));
        assertEquals(2, execute("--package", " ", "list"));
        assertTrue(err.toString().contains("AOC_PACKAGE"));
    }

    @Test
    void reportsFailuresFromTheSolverOnStandardError() {
        assertEquals(1, execute("--package", "example.failing", "run", "2025", "1"));
        assertTrue(err.toString().contains("2025/01 official part 1"));
        assertTrue(err.toString().contains("solver failed"));
        assertEquals("", out.toString());
    }

    @Test
    void filtersLanguagesBeforeRunningAndLabelsEachAnswer() {
        assertEquals(0, execute("run", "2025", "1", "--package", "example.puzzles",
                "--part", "1", "--sample", "1", "--language", "Kotlin,JAVA"));
        assertTrue(out.toString().contains("[java] 2025/01 sample-01 part 1: one-example"));
        out.getBuffer().setLength(0);
        assertEquals(1, execute("run", "2025", "--language", "scala", "--package", "example.puzzles"));
        assertEquals("", out.toString());
        assertEquals(2, execute("run", "2025", "--language", "python", "--package", "example.puzzles"));
    }

    @Test
    void helpWorksWithoutAProjectPackage() {
        assertEquals(0, execute("run", "--help"));
        assertTrue(out.toString().contains("--sample"));
    }
}
