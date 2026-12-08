package io.github.enchf.aoc.cli;

import io.github.enchf.aoc.discovery.ProblemDiscovery;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.discovery.SolverLanguage;
import io.github.enchf.aoc.execution.EditionPlan;
import io.github.enchf.aoc.execution.ProblemId;
import io.github.enchf.aoc.execution.ProblemPlan;
import io.github.enchf.aoc.execution.ProblemRunner;
import io.github.enchf.aoc.execution.RunPlan;
import io.github.enchf.aoc.input.ClasspathInputLoader;
import io.github.enchf.aoc.input.InputSelection;
import io.github.enchf.aoc.result.ExecutionStatus;
import io.github.enchf.aoc.result.ProblemExecutionResult;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.concurrent.Callable;

@Command(name = "run", mixinStandardHelpOptions = true,
        description = "Run a day or all discovered days in an edition.")
final class RunCommand implements Callable<Integer> {
    @ParentCommand
    private AocCli cli;
    @Spec
    private CommandSpec spec;

    @Parameters(index = "0", paramLabel = "YEAR", description = "Edition year.")
    private int year;
    @Parameters(index = "1", arity = "0..1", paramLabel = "DAY", description = "Puzzle day (1-25).")
    private Integer day;
    @Option(names = "--part", paramLabel = "1|2", description = "Run only the selected part.")
    private Integer part;
    @Option(names = "--sample", paramLabel = "N", description = "Use numbered sample N (1-99).")
    private Integer sample;
    @Option(names = "--all-inputs", description = "Run the official input and every available sample input.")
    private boolean allInputs;

    @Option(names = "--show-description", description = "Print the Markdown description before each day's results.")
    private boolean showDescription;

    @Option(names = "--language", paramLabel = "LANG", split = ",", converter = SolverLanguageConverter.class,
            description = "Run only these languages: java, kotlin, scala, groovy, other. Repeat or separate with commas.")
    private Set<SolverLanguage> languages = Set.of();

    private RunPlan plan() {
        Set<PuzzlePart> parts = part == null ? Set.of() : switch (part) {
            case 1 -> Set.of(PuzzlePart.ONE);
            case 2 -> Set.of(PuzzlePart.TWO);
            default -> throw new IllegalArgumentException("--part must be 1 or 2");
        };
        if (allInputs && sample != null) {
            throw new IllegalArgumentException("--all-inputs cannot be combined with --sample");
        }
        List<InputSelection> inputs = allInputs
                ? List.of(InputSelection.official(), InputSelection.allSamples())
                : sample == null ? List.of() : List.of(InputSelection.sample(sample));
        if (day == null) {
            var edition = EditionPlan.builder().year(year).parts(parts).inputs(inputs).build();
            return RunPlan.builder().includeEdition(edition).build();
        }
        var problem = ProblemPlan.builder().edition(year).day(day).parts(parts).inputs(inputs).build();
        return RunPlan.builder().includeProblem(problem).build();
    }

    @Override
    public Integer call() {
        RunPlan plan;
        try {
            plan = plan();
        } catch (IllegalArgumentException ex) {
            throw new CommandLine.ParameterException(spec.commandLine(), ex.getMessage(), ex);
        }
        var discovery = ProblemDiscovery.builder().packageName(cli.solverPackage()).languages(languages).build();
        var runner = new ProblemRunner(discovery, new ClasspathInputLoader());
        var report = runner.run(plan);
        var err = spec.commandLine().getErr();
        AocCli.printDiscoveryIssues(report.discoveryReport(), err);
        report.issues().forEach(issue -> err.printf("%s: %s%n", issue.target(), issue.message()));
        boolean failed = !report.discoveryReport().issues().isEmpty() || !report.issues().isEmpty();
        var byDay = report.results().stream().collect(Collectors.groupingBy(
                result -> result.problem().day(), TreeMap::new, Collectors.toList()));
        if (showDescription) {
            // A selected solver can have no results when its input could not be loaded.
            for (var problem : report.discoveryReport().problems()) {
                if (problem.edition() == year && (day == null || problem.day() == day)) {
                    byDay.putIfAbsent(problem.day(), List.of());
                }
            }
        }
        for (var entry : byDay.entrySet()) {
            if (showDescription) {
                printDescription(entry.getKey());
            }
            for (var result : entry.getValue()) {
                if (!printResult(result)) {
                    failed = true;
                }
            }
        }
        return failed ? 1 : 0;
    }

    private void printDescription(int puzzleDay) {
        try {
            String markdown = cli.readDescription(new ProblemId(year, puzzleDay));
            var out = spec.commandLine().getOut();
            out.print(markdown);
            if (!markdown.endsWith("\n") && !markdown.endsWith("\r")) {
                out.println();
            }
            out.flush();
        } catch (IOException e) {
            spec.commandLine().getErr().println("Warning: " + e.getMessage());
        }
    }

    private boolean printResult(ProblemExecutionResult result) {
        var out = spec.commandLine().getOut();
        var err = spec.commandLine().getErr();
        boolean succeeded = true;
        for (var partResult : result.parts()) {
            String label = "[%s] %d/%02d %s part %d".formatted(
                    result.problem().language().displayName(), result.problem().edition(), result.problem().day(),
                    result.input().name(), partResult.part() == PuzzlePart.ONE ? 1 : 2);
            if (partResult.status() == ExecutionStatus.SUCCEEDED) {
                out.printf("%s: %s (%d ms)%n", label, partResult.answer(), partResult.duration().toMillis());
            } else {
                String location = formatLocation(partResult.errorLocation());
                err.printf("%s: %s%s%n", label, partResult.error(), location);
                succeeded = false;
            }
        }
        return succeeded;
    }

    private static String formatLocation(StackTraceElement location) {
        if (location == null || location.getLineNumber() < 1) {
            return "";
        }
        String source = location.getFileName() == null ? location.getClassName() : location.getFileName();
        return " (" + source + ":" + location.getLineNumber() + ")";
    }
}
