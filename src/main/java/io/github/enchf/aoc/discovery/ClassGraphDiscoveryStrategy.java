package io.github.enchf.aoc.discovery;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.classgraph.ClassGraph;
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
                    .getNames()
                    .stream()
                    .map(className -> load(className, classLoader))
                    .collect(Collectors.partitioningBy(LoadAttempt::loaded));

            List<Class<?>> candidates = attempts.get(true).stream()
                    .<Class<?>>map(LoadAttempt::loadedClass)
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

    private static LoadAttempt load(String className, ClassLoader classLoader) {
        try {
            // Use the application's context classloader and avoid running static initializers.
            return new LoadAttempt(className, Class.forName(className, false, classLoader), null);
        } catch (ClassNotFoundException | LinkageError | SecurityException exception) {
            return new LoadAttempt(className, null, exception);
        }
    }

    private record LoadAttempt(String className, Class<?> loadedClass, Throwable failure) {
        private boolean loaded() {
            return loadedClass != null;
        }
    }
}
