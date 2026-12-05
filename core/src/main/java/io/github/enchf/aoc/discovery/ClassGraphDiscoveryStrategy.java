package io.github.enchf.aoc.discovery;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfo;
import io.github.classgraph.ScanResult;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Discovers annotated problem classes by scanning the classpath and module path with ClassGraph. */
public final class ClassGraphDiscoveryStrategy implements DiscoveryStrategy {
    /** {@inheritDoc} */
    @Override
    public DiscoveryOutcome<Class<?>> findCandidates(Set<String> packages) {
        var result = findSolverCandidates(packages, Set.of());
        return new DiscoveryOutcome<>(result.items().stream().map(Candidate::type).toList(), result.issues());
    }

    /** {@inheritDoc} */
    @Override
    public DiscoveryOutcome<Candidate> findSolverCandidates(Set<String> packages, Set<SolverLanguage> languages) {
        Optional.ofNullable(packages)
                .filter(Predicate.not(Set::isEmpty))
                .orElseThrow(() -> new IllegalArgumentException("At least one package must be provided for scanning"));

        String[] packageNames = packages.toArray(String[]::new);
        try (ScanResult scanResult = new ClassGraph()
                .enableClasspath()
                .enableNonSystemModules()
                .enableClassInfo()
                .enableAnnotationInfo()
                .acceptPackages(packageNames)
                .scan()) {
            ClassLoader classLoader = Optional
                    .ofNullable(Thread.currentThread().getContextClassLoader())
                    .orElseGet(ClassGraphDiscoveryStrategy.class::getClassLoader);

            Map<Boolean, List<LoadAttempt>> attempts = scanResult
                    .getClassesWithAnnotation(AdventProblem.class.getName())
                    .stream()
                    .filter(info -> languages.isEmpty() || languages.contains(SolverLanguage.fromSourceFile(info.getSourceFile())))
                    .map(info -> load(info, classLoader))
                    .collect(Collectors.partitioningBy(LoadAttempt::loaded));

            List<Candidate> candidates = attempts.get(true).stream()
                    .map(LoadAttempt::candidate)
                    .toList();

            List<DiscoveryIssue> issues = attempts.get(false).stream()
                    .map(attempt -> new DiscoveryIssue(
                            List.of(attempt.className()),
                            "Could not load discovered Advent of Code problem class",
                            attempt.failure()))
                    .toList();

            return new DiscoveryOutcome<>(candidates, issues);
        }
    }

    private static LoadAttempt load(ClassInfo info, ClassLoader classLoader) {
        String className = info.getName();
        try {
            // Use the application's context classloader and avoid running static initializers.
            Class<?> type = Class.forName(className, false, classLoader);
            return new LoadAttempt(className, new Candidate(type, SolverLanguage.fromSourceFile(info.getSourceFile())), null);
        } catch (ClassNotFoundException | LinkageError | SecurityException exception) {
            return new LoadAttempt(className, null, exception);
        }
    }

    private record LoadAttempt(String className, Candidate candidate, Throwable failure) {
        private boolean loaded() {
            return candidate != null;
        }
    }
}
