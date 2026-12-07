package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.discovery.SolverLanguage;
import io.github.enchf.aoc.execution.ProblemId;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

import javax.lang.model.SourceVersion;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.CREATE_NEW;
import static java.nio.file.StandardOpenOption.WRITE;

@Command(name = "new", mixinStandardHelpOptions = true,
        description = "Create a solver class, its inputs, and a Markdown description.")
final class NewCommand implements Callable<Integer> {
    private final Path project;
    @ParentCommand private AocCli cli;
    @Spec private CommandSpec spec;
    @Parameters(index = "0", paramLabel = "YEAR", description = "Edition year.") private int year;
    @Parameters(index = "1", paramLabel = "DAY", description = "Puzzle day (1-25).") private int day;
    @Parameters(index = "2", paramLabel = "LANGUAGE", converter = SolverLanguageConverter.class, description = "java, scala, kotlin, or groovy")
    private SolverLanguage language;
    @Option(names = "--class", paramLabel = "NAME", description = "Simple class name (default: DayDD).")
    private String requestedClassName;

    private static final Map<SolverLanguage, Set<String>> RESERVED_NAMES = Map.of(
            SolverLanguage.JAVA, Set.of("var", "yield", "record", "sealed", "permits"),
            SolverLanguage.SCALA, Set.of("def", "val", "var", "trait", "object", "type", "match", "with", "forSome",
                    "then", "implicit", "lazy", "override", "extends", "given", "export", "yield"),
            SolverLanguage.KOTLIN, Set.of("as", "fun", "in", "is", "object", "typealias", "val", "var", "when", "typeof"),
            SolverLanguage.GROOVY, Set.of("as", "def", "in", "trait", "var", "record", "sealed", "permits"));

    private boolean acceptsClassName(String name) {
        return SourceVersion.isIdentifier(name) && !SourceVersion.isKeyword(name)
                && name.codePoints().noneMatch(Character::isIdentifierIgnorable)
                && !RESERVED_NAMES.get(language).contains(name) && (language != SolverLanguage.KOTLIN || !name.contains("$"));
    }

    private Path sourcePath(SolverLanguage sourceLanguage, String pkg, String className) {
        return project.resolve(Path.of("src/main", sourceLanguage.displayName(), pkg.replace('.', '/'),
                className + "." + sourceLanguage.extension()));
    }

    NewCommand() {
        this(Path.of(""));
    }

    NewCommand(Path project) {
        this.project = project;
    }

    @Override
    public Integer call() {
        try {
            new ProblemId(year, day);
        } catch (IllegalArgumentException e) {
            throw new CommandLine.ParameterException(spec.commandLine(), e.getMessage());
        }
        String pkg = cli.solverPackage();
        String padded = String.format(Locale.ROOT, "%02d", day);
        String className = requestedClassName == null ? "Day" + padded : requestedClassName;
        if (language == SolverLanguage.OTHER) {
            throw new CommandLine.ParameterException(spec.commandLine(), "Choose java, scala, kotlin, or groovy.");
        }
        if (!acceptsClassName(className)) {
            throw new CommandLine.ParameterException(spec.commandLine(), "Invalid class name: " + className);
        }
        // Serialize generators for different languages targeting the same puzzle.
        try {
            Path target = Files.createDirectories(project.resolve("target"));
            try (var channel = FileChannel.open(target.resolve("aoc-new.lock"), CREATE, WRITE);
                 var lock = channel.lock()) {
                generate(pkg, padded, className);
            }
            return 0;
        } catch (IOException e) {
            spec.commandLine().getErr().println(e.getMessage());
            return 1;
        }
    }

    private void generate(String pkg, String padded, String className) throws IOException {
        var discovery = AocCli.discovery(pkg).discover();
        for (var problem : discovery.problems()) {
            if (problem.edition() == year && problem.day() == day && problem.language() == language) {
                throw new IOException("A solver already exists for " + year + "/" + padded
                        + ": " + problem.solverClass().getName());
            }
        }
        for (SolverLanguage candidate : RESERVED_NAMES.keySet()) {
            Path existing = sourcePath(candidate, pkg, className);
            if (Files.exists(existing)) {
                throw new IOException("Class already exists at " + existing + ". Choose another name with --class or another package with --package.");
            }
        }

        Path source = sourcePath(language, pkg, className);
        String contents = template()
                .replace("{{package}}", pkg).replace("{{class}}", className)
                .replace("{{year}}", Integer.toString(year)).replace("{{day}}", Integer.toString(day));
        Path inputs = project.resolve(PuzzleFiles.dayDirectory(year, day));
        Files.createDirectories(inputs.resolve("samples"));
        ensureFile(inputs.resolve(PuzzleFiles.DESCRIPTION));
        ensureFile(inputs.resolve("input.txt"));
        ensureFile(inputs.resolve("samples/01.txt"));
        Files.createDirectories(source.getParent());
        Files.writeString(source, contents, CREATE_NEW, WRITE);
        spec.commandLine().getOut().printf("Class: %s%nInputs: %s%n", source, inputs);
    }

    private String template() throws IOException {
        String name = "templates/Day." + language.extension() + ".tpl";
        try (var stream = NewCommand.class.getResourceAsStream(name)) {
            if (stream == null) {
                throw new IOException("Missing CLI template: " + name);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void ensureFile(Path file) throws IOException {
        try {
            Files.createFile(file);
        } catch (FileAlreadyExistsException e) {
            if (!Files.isRegularFile(file)) {
                throw new IOException("Expected a regular file at " + file, e);
            }
        }
    }
}
