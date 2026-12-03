package io.github.enchf.aoc.discovery;

import java.util.Set;

/**
 * Finds classes annotated as Advent of Code problems within the given packages.
 */
public interface DiscoveryStrategy {
    /**
     * Finds candidate solver classes in the specified packages.
     *
     * @param packages package names to scan, including their subpackages
     * @return successfully loaded candidate classes and any non-fatal loading issues
     */
    DiscoveryOutcome<Class<?>> findCandidates(Set<String> packages);
}
