package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.execution.ProblemId;
import io.github.enchf.aoc.input.InputSelection;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.Callable;

import static java.nio.file.LinkOption.NOFOLLOW_LINKS;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.WRITE;

@Command(name = "input", mixinStandardHelpOptions = true, subcommands = InputCommand.Add.class,
        description = "Manage puzzle input files.")
final class InputCommand {
    private final Path project;
    private final InputStream stdin;

    InputCommand() {
        this(Path.of(""), System.in);
    }

    InputCommand(Path project, InputStream stdin) {
        this.project = project;
        this.stdin = stdin;
    }

    @Command(name = "add", mixinStandardHelpOptions = true,
            description = "Create an official input or a numbered sample, or fill an existing empty file.")
    static final class Add implements Callable<Integer> {
        @ParentCommand private InputCommand input;
        @Spec private CommandSpec spec;
        @Parameters(index = "0", paramLabel = "YEAR", description = "Edition year.") private int year;
        @Parameters(index = "1", paramLabel = "DAY", description = "Puzzle day (1-25).") private int day;
        @Option(names = "--sample", arity = "0..1", fallbackValue = "auto", paramLabel = "N",
                description = "Sample number (1-99). Omit the number to use the first available slot.")
        private String sample;
        @Option(names = "--from", paramLabel = "FILE|-",
                description = "Copy from FILE or read stdin with -. Omit to create an empty file.")
        private Path source;

        @Override
        public Integer call() {
            Integer number = null;
            try {
                new ProblemId(year, day);
                if (sample != null && !sample.equals("auto")) {
                    number = InputSelection.sample(Integer.parseInt(sample)).sampleNumber();
                }
            } catch (IllegalArgumentException e) {
                throw new CommandLine.ParameterException(spec.commandLine(), e.getMessage());
            }

            Path directory = input.project.resolve(String.format(Locale.ROOT, "src/main/resources/aoc/%d/day-%02d", year, day));
            try {
                // Coordinate with new, which can create empty inputs for this same puzzle.
                Path lockFile = Files.createDirectories(input.project.resolve("target")).resolve("aoc-new.lock");
                try (var channel = FileChannel.open(lockFile, CREATE, WRITE); var lock = channel.lock()) {
                    Path destination = sample == null ? directory.resolve("input.txt")
                            : sampleFile(directory.resolve("samples"), number);
                    writeInput(destination);
                    spec.commandLine().getOut().println(destination);
                }
                return 0;
            } catch (IOException e) {
                spec.commandLine().getErr().println(e.getMessage());
                return 1;
            }
        }

        private Path sampleFile(Path samples, Integer number) throws IOException {
            if (number != null) {
                return samples.resolve(String.format(Locale.ROOT, "%02d.txt", number));
            }
            for (int i = 1; i <= 99; i++) {
                Path file = samples.resolve(String.format(Locale.ROOT, "%02d.txt", i));
                if (Files.notExists(file, NOFOLLOW_LINKS)) {
                    return file;
                }
            }
            throw new IOException("All 99 sample numbers are in use in " + samples);
        }

        private void writeInput(Path destination) throws IOException {
            Files.createDirectories(destination.getParent());
            boolean exists = Files.exists(destination, NOFOLLOW_LINKS);
            if (exists && (!Files.isRegularFile(destination, NOFOLLOW_LINKS) || Files.size(destination) != 0)) {
                throw new IOException("Input already exists: " + destination);
            }
            if (source == null) {
                if (!exists) {
                    Files.createFile(destination);
                }
                return;
            }

            Path staged = Files.createTempFile(destination.getParent(), ".aoc-input-", ".tmp");
            try {
                if (source.toString().equals("-")) {
                    Files.copy(input.stdin, staged, REPLACE_EXISTING);
                } else {
                    try (InputStream file = Files.newInputStream(input.project.resolve(source))) {
                        Files.copy(file, staged, REPLACE_EXISTING);
                    }
                }
                if (exists) {
                    Files.move(staged, destination, REPLACE_EXISTING);
                } else {
                    Files.move(staged, destination);
                }
            } finally {
                Files.deleteIfExists(staged);
            }
        }
    }
}
