package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.discovery.DiscoveryReport;
import io.github.enchf.aoc.discovery.ProblemDiscovery;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Spec;

import java.io.PrintWriter;

/** Command-line entry point for a solutions project's runtime classpath. */
@Command(name = "aoc", mixinStandardHelpOptions = true, subcommands = {RunCommand.class, NewCommand.class},
        description = "Create, discover and run Advent of Code solutions.")
public final class AocCli {
    @Spec
    private CommandSpec spec;

    @Option(names = "--package", scope = CommandLine.ScopeType.INHERIT, paramLabel = "PACKAGE",
            defaultValue = "${env:AOC_PACKAGE}", description = "Solver package (defaults to AOC_PACKAGE).")
    private String packageName;

    /** Runs the command and returns its exit code to the shell.
     * @param args command-line arguments
     */
    public static void main(String... args) {
        System.exit(new CommandLine(new AocCli()).execute(args));
    }

    String solverPackage() {
        if (packageName == null || packageName.isBlank()) {
            throw new CommandLine.ParameterException(spec.commandLine(), "Set --package or AOC_PACKAGE.");
        }
        return packageName;
    }

    ProblemDiscovery discovery() {
        return ProblemDiscovery.builder().packageName(solverPackage()).build();
    }

    @Command(name = "list", mixinStandardHelpOptions = true, description = "List discovered puzzle solvers.")
    int list() {
        DiscoveryReport report = discovery().discover();
        PrintWriter out = spec.commandLine().getOut();
        for (var solver : report.problems()) {
            out.printf("%d/%02d  %s%n", solver.edition(), solver.day(), solver.solverClass().getName());
        }
        if (report.problems().isEmpty()) {
            out.printf("No solvers found in %s.%n", packageName);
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
