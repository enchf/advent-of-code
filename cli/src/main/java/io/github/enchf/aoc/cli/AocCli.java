package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.discovery.DiscoveryReport;
import io.github.enchf.aoc.discovery.ProblemDiscovery;
import io.github.enchf.aoc.execution.ProblemId;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

import javax.lang.model.SourceVersion;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Properties;

/** Command-line entry point for a solutions project's runtime classpath. */
@Command(name = "aoc", mixinStandardHelpOptions = true, subcommands = {RunCommand.class, NewCommand.class, InputCommand.class},
        description = "Create, discover and run Advent of Code solutions.")
public final class AocCli {
    private final Path configFile;
    private final String environmentPackage;

    /** Creates the CLI for the current project and environment. */
    public AocCli() {
        this(Path.of("aoc.properties"), System.getenv("AOC_PACKAGE"));
    }

    AocCli(Path configFile, String environmentPackage) {
        this.configFile = configFile;
        this.environmentPackage = environmentPackage;
    }

    @Spec
    private CommandSpec spec;

    @Option(names = "--package", scope = CommandLine.ScopeType.INHERIT, paramLabel = "PACKAGE",
            description = "Solver package (overrides AOC_PACKAGE and aoc.package in aoc.properties).")
    private String packageName;

    /** Runs the command and returns its exit code to the shell.
     * @param args command-line arguments
     */
    public static void main(String... args) {
        System.exit(new CommandLine(new AocCli()).execute(args));
    }

    String solverPackage() {
        String value = packageName;
        if (value == null) {
            value = environmentPackage == null || environmentPackage.isBlank()
                    ? projectPackage() : environmentPackage;
        }
        if (value == null || value.isBlank()) {
            throw new CommandLine.ParameterException(spec.commandLine(),
                    "Set --package, AOC_PACKAGE or aoc.package in aoc.properties.");
        }
        String pkg = value.strip();
        if (!SourceVersion.isName(pkg)) {
            throw new CommandLine.ParameterException(spec.commandLine(), "Invalid JVM package: " + pkg);
        }
        return pkg;
    }

    private String projectPackage() {
        var properties = new Properties();
        try (var reader = Files.newBufferedReader(configFile)) {
            properties.load(reader);
            return properties.getProperty("aoc.package");
        } catch (NoSuchFileException e) {
            return null;
        } catch (IOException | IllegalArgumentException e) {
            throw new CommandLine.ParameterException(spec.commandLine(),
                    "Could not read " + configFile + ": " + e.getMessage(), e);
        }
    }

    String readDescription(ProblemId puzzle) throws IOException {
        Path file = configFile.resolveSibling(PuzzleFiles.dayDirectory(puzzle.edition(), puzzle.day()))
                .resolve(PuzzleFiles.DESCRIPTION);
        String markdown;
        try {
            markdown = Files.readString(file);
        } catch (NoSuchFileException e) {
            throw new IOException("Description not found: " + file, e);
        } catch (IOException e) {
            throw new IOException("Could not read " + file + ": " + e.getMessage(), e);
        }
        if (markdown.isBlank()) {
            throw new IOException("Description is blank: " + file);
        }
        return markdown;
    }

    @Command(name = "show", mixinStandardHelpOptions = true, description = "Print a puzzle's Markdown description.")
    int show(@Parameters(index = "0", paramLabel = "YEAR", description = "Edition year.") int year,
             @Parameters(index = "1", paramLabel = "DAY", description = "Puzzle day (1-25).") int day) {
        try {
            spec.commandLine().getOut().print(readDescription(new ProblemId(year, day)));
            spec.commandLine().getOut().flush();
            return 0;
        } catch (IllegalArgumentException e) {
            throw new CommandLine.ParameterException(spec.commandLine().getSubcommands().get("show"), e.getMessage());
        } catch (IOException e) {
            spec.commandLine().getErr().println(e.getMessage());
            return 1;
        }
    }

    static ProblemDiscovery discovery(String pkg) {
        return ProblemDiscovery.builder().packageName(pkg).build();
    }

    @Command(name = "list", mixinStandardHelpOptions = true, description = "List discovered puzzle solvers.")
    int list() {
        String pkg = solverPackage();
        DiscoveryReport report = discovery(pkg).discover();
        PrintWriter out = spec.commandLine().getOut();
        for (var solver : report.problems()) {
            out.printf("%d/%02d  [%s] %s%n", solver.edition(), solver.day(),
                    solver.language().displayName(), solver.solverClass().getName());
        }
        if (report.problems().isEmpty()) {
            out.printf("No solvers found in %s.%n", pkg);
        }
        printDiscoveryIssues(report, spec.commandLine().getErr());
        return report.issues().isEmpty() ? 0 : 1;
    }

    static void printDiscoveryIssues(DiscoveryReport report, PrintWriter err) {
        for (var issue : report.issues()) {
            err.printf("%s: %s%n", String.join(", ", issue.classNames()), issue.message());
        }
    }
}
