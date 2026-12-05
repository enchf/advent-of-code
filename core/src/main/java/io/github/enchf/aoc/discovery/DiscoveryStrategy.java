package io.github.enchf.aoc.discovery;

import java.util.Set;

/**
 * Finds classes annotated as Advent of Code problems within the given packages.
 */
public interface DiscoveryStrategy {
    /** A class and the language identified by the discovery strategy. */
    record Candidate(Class<?> type, SolverLanguage language) { }

    /**
     * Discovers candidates with their source languages. Strategies without source metadata
     * still participate in unfiltered runs.
     * @param packages packages to scan
     * @param languages requested languages, or an empty set for all languages
     * @return candidates with source language and loading diagnostics
     */
    default DiscoveryOutcome<Candidate> findSolverCandidates(Set<String> packages, Set<SolverLanguage> languages) {
        var result = findCandidates(packages);
        return new DiscoveryOutcome<>(result.items().stream()
                .map(type -> new Candidate(type, SolverLanguage.OTHER)).toList(), result.issues());
    }

    /**
     * Finds candidate solver classes in the specified packages.
     *
     * @param packages package names to scan, including their subpackages
     * @return successfully loaded candidate classes and any non-fatal loading issues
     */
    DiscoveryOutcome<Class<?>> findCandidates(Set<String> packages);
}
