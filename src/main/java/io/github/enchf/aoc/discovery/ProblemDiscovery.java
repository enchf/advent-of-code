package io.github.enchf.aoc.discovery;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;
import io.github.enchf.aoc.api.PartTwoSolver;
import lombok.Builder;
import lombok.Singular;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Discovers and validates Advent of Code problem solver classes.
 *
 * <p>Configure the packages to scan and, optionally, a discovery strategy with
 * the Lombok-generated builder. If no strategy is supplied, ClassGraph is used.
 */
public final class ProblemDiscovery {
    private final Set<String> packages;
    private final DiscoveryStrategy strategy;

    /** Creates a configured discovery service. Use {@link #builder()} to configure it. */
    @Builder
    private ProblemDiscovery(@Singular("packageName") Set<String> packages,
                             DiscoveryStrategy strategy) {
        Objects.requireNonNull(packages, "packages must not be null");
        if (packages.isEmpty()) {
            throw new IllegalArgumentException("At least one package must be configured");
        }

        Set<String> uniquePackages = new LinkedHashSet<>();
        for (String packageName : packages) {
            if (packageName == null || packageName.isBlank()) {
                throw new IllegalArgumentException("Package names must not be null or blank");
            }
            uniquePackages.add(packageName.trim());
        }
        this.packages = Collections.unmodifiableSet(uniquePackages);
        this.strategy = strategy == null ? new ClassGraphDiscoveryStrategy() : strategy;
    }

    /**
     * Discovers and validates problems in the configured packages.
     *
     * @return validated problems sorted by edition and day, plus non-fatal discovery issues
     */
    public DiscoveryReport discover() {
        DiscoveryOutcome<Class<?>> candidates = Objects.requireNonNull(
                strategy.findCandidates(packages), "Discovery strategy must return an outcome");
        List<DiscoveryIssue> issues = new ArrayList<>(candidates.issues());
        Map<ProblemKey, List<ProblemDescriptor>> groupedProblems = new LinkedHashMap<>();

        for (Class<?> candidate : candidates.items()) {
            Optional<ProblemDescriptor> descriptor = describe(candidate, issues);
            descriptor.ifPresent(problem -> {
                ProblemKey key = new ProblemKey(problem.edition(), problem.day());
                groupedProblems.computeIfAbsent(key, ignored -> new ArrayList<>()).add(problem);
            });
        }

        List<ProblemDescriptor> problems = new ArrayList<>();
        for (Map.Entry<ProblemKey, List<ProblemDescriptor>> entry : groupedProblems.entrySet()) {
            List<ProblemDescriptor> samePuzzle = entry.getValue();
            if (samePuzzle.size() > 1) {
                ProblemKey key = entry.getKey();
                List<String> classNames = samePuzzle.stream()
                        .map(problem -> problem.solverClass().getName())
                        .toList();
                issues.add(new DiscoveryIssue(
                        classNames,
                        "Multiple solver classes are defined for edition "
                                + key.edition() + ", day " + key.day(),
                        null));
            } else {
                problems.add(samePuzzle.get(0));
            }
        }

        problems.sort(Comparator.comparingInt(ProblemDescriptor::edition)
                .thenComparingInt(ProblemDescriptor::day));
        return new DiscoveryReport(problems, issues);
    }

    private static Optional<ProblemDescriptor> describe(
            Class<?> candidate,
            List<DiscoveryIssue> issues
    ) {
        AdventProblem annotation = candidate.getAnnotation(AdventProblem.class);
        if (annotation == null) {
            issues.add(issue(candidate, "Discovered class is not annotated with @AdventProblem", null));
            return Optional.empty();
        }
        if (candidate.isInterface() || Modifier.isAbstract(candidate.getModifiers())) {
            issues.add(issue(candidate, "Advent of Code solver must be a concrete class", null));
            return Optional.empty();
        }
        if (annotation.edition() < 2015 || annotation.day() < 1 || annotation.day() > 25) {
            issues.add(issue(candidate, "Advent of Code edition must be 2015 or later and day must be between 1 and 25", null));
            return Optional.empty();
        }

        Set<PuzzlePart> parts = EnumSet.noneOf(PuzzlePart.class);
        if (PartOneSolver.class.isAssignableFrom(candidate)) {
            parts.add(PuzzlePart.ONE);
        }
        if (PartTwoSolver.class.isAssignableFrom(candidate)) {
            parts.add(PuzzlePart.TWO);
        }
        if (parts.isEmpty()) {
            issues.add(issue(candidate, "Advent of Code solver must implement "
                    + PartOneSolver.class.getSimpleName() + " or "
                    + PartTwoSolver.class.getSimpleName(), null));
            return Optional.empty();
        }

        Optional<DiscoveryIssue> constructorIssue = publicNoArgsConstructorIssue(candidate);
        if (constructorIssue.isPresent()) {
            issues.add(constructorIssue.get());
            return Optional.empty();
        }

        return Optional.of(new ProblemDescriptor(annotation.edition(), annotation.day(), candidate, parts));
    }

    private static Optional<DiscoveryIssue> publicNoArgsConstructorIssue(Class<?> candidate) {
        try {
            Constructor<?> constructor = candidate.getDeclaredConstructor();
            if (!Modifier.isPublic(candidate.getModifiers()) || !Modifier.isPublic(constructor.getModifiers())) {
                return Optional.of(issue(candidate,
                        "Advent of Code solver must have a public no-argument constructor and be a public class",
                        null));
            }
            return Optional.empty();
        } catch (NoSuchMethodException exception) {
            return Optional.of(issue(candidate,
                    "Advent of Code solver must have a public no-argument constructor",
                    exception));
        }
    }

    private static DiscoveryIssue issue(Class<?> candidate, String message, Throwable cause) {
        return new DiscoveryIssue(List.of(candidate.getName()), message, cause);
    }

    private record ProblemKey(int edition, int day) { }
}
