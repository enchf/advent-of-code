package io.github.enchf.aoc.cli;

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
import java.util.Set;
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
    @Option(names = "--class", paramLabel = "NOMBRE", description = "Nombre simple de la clase (por defecto: DayDD).")
    private String requestedClassName;

    private enum Language {
        JAVA("java", "var", "yield", "record", "sealed", "permits"),
        SCALA("scala", "def", "val", "var", "trait", "object", "type", "match", "with", "forSome",
                "then", "implicit", "lazy", "override", "extends", "given", "export", "yield"),
        KOTLIN("kt", "as", "fun", "in", "is", "object", "typealias", "val", "var", "when", "typeof"),
        GROOVY("groovy", "as", "def", "in", "trait", "var", "record", "sealed", "permits");

        final String extension;

        private final Set<String> reservedNames;

        Language(String extension, String... reservedNames) {
            this.reservedNames = Set.of(reservedNames);
            this.extension = extension;
        }

        boolean acceptsClassName(String name) {
            return SourceVersion.isIdentifier(name) && !SourceVersion.isKeyword(name)
                    && name.codePoints().noneMatch(Character::isIdentifierIgnorable)
                    && !reservedNames.contains(name) && (this != KOTLIN || !name.contains("$"));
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
        String pkg = cli.solverPackage();
        String padded = String.format(Locale.ROOT, "%02d", day);
        String className = requestedClassName == null ? "Day" + padded : requestedClassName;
        if (!language.acceptsClassName(className)) {
            throw new CommandLine.ParameterException(spec.commandLine(), "Nombre de clase inválido: " + className);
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
            if (problem.edition() == year && problem.day() == day) {
                throw new IOException("Ya existe una solución para " + year + "/" + padded
                        + ": " + problem.solverClass().getName());
            }
        }
        for (Language candidate : Language.values()) {
            Path existing = project.resolve(candidate.sourcePath(pkg, className));
            if (Files.exists(existing)) {
                throw new IOException("Ya existe la clase " + existing + ". Elige otro nombre con --class u otro paquete con --package.");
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
