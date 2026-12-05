package io.github.enchf.aoc.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class InputCommandTest {
    @TempDir Path project;
    private InputStream stdin = InputStream.nullInputStream();

    private int execute(String... args) {
        var factory = new CommandLine.IFactory() {
            public <K> K create(Class<K> type) throws Exception {
                return type == InputCommand.class ? type.cast(new InputCommand(project, stdin))
                        : CommandLine.defaultFactory().create(type);
            }
        };
        var cli = new CommandLine(new AocCli(project.resolve("aoc.properties"), null), factory);
        return cli.execute(Stream.concat(Stream.of("input", "add"), Stream.of(args)).toArray(String[]::new));
    }

    private Path day() {
        return project.resolve("src/main/resources/aoc/2026/day-03");
    }

    @Test
    void fillsAnEmptyOfficialInputFromFileAndPreservesItsBytes() throws IOException {
        assertEquals(0, execute("2026", "3"));
        Path official = day().resolve("input.txt");
        assertEquals(0, Files.size(official));
        byte[] contents = {65, 13, 10, 32, 66};
        Files.write(project.resolve("download.txt"), contents);
        assertEquals(0, execute("2026", "3", "--from", "download.txt"));
        assertEquals(1, execute("2026", "3", "--from", "-"));
        assertEquals(1, execute("2026", "3"));
        assertArrayEquals(contents, Files.readAllBytes(official));
    }

    @Test
    void choosesFirstFreeSampleAndReadsExplicitSampleFromStdin() throws IOException {
        assertEquals(0, execute("2026", "3", "--sample"));
        assertEquals(0, execute("2026", "3", "--sample", "03"));
        byte[] contents = {10, 32, 67};
        stdin = new ByteArrayInputStream(contents);
        assertEquals(0, execute("2026", "3", "--sample", "--from", "-"));
        assertArrayEquals(contents, Files.readAllBytes(day().resolve("samples/02.txt")));
        stdin = new ByteArrayInputStream(contents);
        assertEquals(0, execute("2026", "3", "--sample", "1", "--from", "-"));
        assertArrayEquals(contents, Files.readAllBytes(day().resolve("samples/01.txt")));
        assertEquals(0, Files.size(day().resolve("samples/03.txt")));
    }

    @Test
    void validatesArgumentsBeforeCreatingResources() {
        assertEquals(2, execute("2014", "3"));
        assertEquals(2, execute("2026", "26"));
        for (String number : new String[]{"0", "100", "bad"}) {
            assertEquals(2, execute("2026", "3", "--sample", number));
        }
        assertFalse(Files.exists(project.resolve("src")));
    }

    @Test
    void reportsWhenAllSampleNumbersAreTaken() throws IOException {
        Path samples = Files.createDirectories(day().resolve("samples"));
        for (int i = 1; i <= 99; i++) {
            Files.createFile(samples.resolve(String.format(java.util.Locale.ROOT, "%02d.txt", i)));
        }
        assertEquals(1, execute("2026", "3", "--sample"));
        assertFalse(Files.exists(samples.resolve("100.txt")));
    }

    @Test
    void failedImportLeavesNoPartialInput() throws IOException {
        assertEquals(1, execute("2026", "3", "--sample", "--from", "missing"));
        assertFalse(Files.exists(day().resolve("samples/01.txt")));
        Files.createDirectory(project.resolve("directory"));
        assertEquals(1, execute("2026", "3", "--from", "directory"));
        assertFalse(Files.exists(day().resolve("input.txt")));
        assertEquals(0, execute("2026", "3"));
        stdin = new InputStream() {
            public int read() throws IOException { throw new IOException("Interrupted input"); }
        };
        assertEquals(1, execute("2026", "3", "--from", "-"));
        assertEquals(0, Files.size(day().resolve("input.txt")));
    }
}
