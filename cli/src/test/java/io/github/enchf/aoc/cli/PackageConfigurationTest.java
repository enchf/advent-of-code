package io.github.enchf.aoc.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PackageConfigurationTest {
    @TempDir Path project;
    private final StringWriter output = new StringWriter();
    private final StringWriter errors = new StringWriter();

    private int execute(String environment, String... args) {
        return new CommandLine(new AocCli(project.resolve("aoc.properties"), environment))
                .setOut(new PrintWriter(output, true))
                .setErr(new PrintWriter(errors, true)).execute(args);
    }

    @Test
    void usesTheFirstExplicitPackageFromFlagEnvironmentOrProject() throws Exception {
        Files.writeString(project.resolve("aoc.properties"), "aoc.package=from.project\n");
        assertEquals(0, execute(null, "list"));
        assertTrue(output.toString().contains("from.project"));
        output.getBuffer().setLength(0);
        assertEquals(0, execute("from.environment", "list"));
        assertTrue(output.toString().contains("from.environment"));
        output.getBuffer().setLength(0);
        assertEquals(0, execute("from.environment", "list", "--package", "from.flag"));
        assertTrue(output.toString().contains("from.flag"));
    }

    @Test
    void requiresAPackageForEachCommandAndKeepsHelpAvailable() {
        assertEquals(2, execute(null, "list"));
        assertEquals(2, execute(null, "new", "2026", "8", "java"));
        assertEquals(2, execute(null, "run", "2026"));
        assertTrue(errors.toString().contains("aoc.properties"));
        assertEquals(0, execute(null, "new", "--help"));
    }

    @Test
    void reportsInvalidPackagesAndOnlyReadsConfigurationWhenNeeded() throws Exception {
        Path config = project.resolve("aoc.properties");
        Files.writeString(config, "aoc.package=bad/name\n");
        assertEquals(2, execute(null, "list"));
        assertTrue(errors.toString().contains("bad/name"));
        Files.writeString(config, "aoc.package=" + (char) 92 + "uZZZZ\n");
        assertEquals(2, execute(null, "list"));
        assertTrue(errors.toString().contains("Could not read"));
        assertEquals(0, execute(null, "--package", "example.puzzles", "list"));
        assertEquals(0, execute(null, "--help"));
    }
}
