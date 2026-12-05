package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.execution.ProblemId;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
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
import java.util.concurrent.Callable;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.CREATE_NEW;
import static java.nio.file.StandardOpenOption.WRITE;

@Command(name = "new", mixinStandardHelpOptions = true,
        description = "Crea la clase de una solución y sus archivos de entrada.")
final class NewCommand implements Callable<Integer> {
    private final Path project;
    @ParentCommand private AocCli cli;
    @Spec private CommandSpec spec;
    @Parameters(index = "0", paramLabel = "AÑO") private int year;
    @Parameters(index = "1", paramLabel = "DÍA") private int day;
    @Parameters(index = "2", paramLabel = "LENGUAJE", converter = LanguageConverter.class, description = "java, scala, kotlin o groovy")
    private Language language;

    private enum Language {
        JAVA("java"), SCALA("scala"), KOTLIN("kt"), GROOVY("groovy");

        final String extension;

        Language(String extension) {
            this.extension = extension;
        }

        Path sourcePath(String pkg, String className) {
            return Path.of("src/main", name().toLowerCase(Locale.ROOT), pkg.replace('.', '/'),
                    className + "." + extension);
        }
    }

    private static final class LanguageConverter implements CommandLine.ITypeConverter<Language> {
        public Language convert(String value) {
            try {
                return Language.valueOf(value.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new CommandLine.TypeConversionException("Expected java, scala, kotlin or groovy: " + value);
            }
        }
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
        String base = cli.solverPackage();
        if (!SourceVersion.isName(base)) {
            throw new CommandLine.ParameterException(spec.commandLine(), "Indica un paquete JVM válido.");
        }
        // Serialize generators for different languages targeting the same puzzle.
        try {
            Path target = Files.createDirectories(project.resolve("target"));
            try (var channel = FileChannel.open(target.resolve("aoc-new.lock"), CREATE, WRITE);
                 var lock = channel.lock()) {
                generate(base);
            }
            return 0;
        } catch (IOException e) {
            spec.commandLine().getErr().println(e.getMessage());
            return 1;
        }
    }

    private void generate(String base) throws IOException {
        String padded = String.format(Locale.ROOT, "%02d", day);
        String pkg = base + ".y" + year;
        String className = "Day" + padded;
        var discovery = cli.discovery().discover();
        for (var problem : discovery.problems()) {
            if (problem.edition() == year && problem.day() == day) {
                throw new IOException("Ya existe una solución para " + year + "/" + padded
                        + ": " + problem.solverClass().getName());
            }
        }
        for (Language candidate : Language.values()) {
            Path existing = project.resolve(candidate.sourcePath(pkg, className));
            if (Files.exists(existing)) {
                throw new IOException("Ya existe la clase " + existing);
            }
        }

        Path source = project.resolve(language.sourcePath(pkg, className));
        String contents = template()
                .replace("{{package}}", pkg).replace("{{class}}", className)
                .replace("{{year}}", Integer.toString(year)).replace("{{day}}", Integer.toString(day));
        Path inputs = project.resolve(Path.of("src/main/resources/aoc", Integer.toString(year), "day-" + padded));
        Files.createDirectories(inputs.resolve("samples"));
        ensureInput(inputs.resolve("input.txt"));
        ensureInput(inputs.resolve("samples/01.txt"));
        Files.createDirectories(source.getParent());
        Files.writeString(source, contents, CREATE_NEW, WRITE);
        spec.commandLine().getOut().printf("Clase: %s%nEntradas: %s%n", source, inputs);
    }

    private String template() throws IOException {
        String name = "templates/Day." + language.extension + ".tpl";
        try (var stream = NewCommand.class.getResourceAsStream(name)) {
            if (stream == null) {
                throw new IOException("Missing CLI template: " + name);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void ensureInput(Path file) throws IOException {
        try {
            Files.createFile(file);
        } catch (FileAlreadyExistsException e) {
            if (!Files.isRegularFile(file)) {
                throw new IOException("Se esperaba un archivo en " + file, e);
            }
        }
    }
}
