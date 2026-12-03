package io.github.enchf.aoc.execution;

import lombok.Builder;
import lombok.Singular;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Immutable declaration of the editions and individual problems to execute.
 *
 * <p>Edition plans provide defaults for their discovered problems. A specific
 * problem plan overrides those defaults, and exclusions are applied last.
 */
public final class RunPlan {
    private final List<EditionPlan> editions;
    private final List<ProblemPlan> problems;
    private final Set<ProblemId> exclusions;

    /** Creates a run plan. Use the builder to declare editions and problems. */
    @Builder
    private RunPlan(@Singular("includeEdition") List<EditionPlan> editions,
                    @Singular("includeProblem") List<ProblemPlan> problems,
                    @Singular("excludeProblem") Set<ProblemId> exclusions) {
        if (editions.isEmpty() && problems.isEmpty()) {
            throw new IllegalArgumentException("A run plan must include at least one edition or problem");
        }
        Set<Integer> editionYears = new HashSet<>();
        for (EditionPlan edition : editions) {
            if (!editionYears.add(edition.year())) {
                throw new IllegalArgumentException("Edition is configured more than once: " + edition.year());
            }
        }
        Set<ProblemId> problemIds = new HashSet<>();
        for (ProblemPlan problem : problems) {
            if (!problemIds.add(problem.id())) {
                throw new IllegalArgumentException("Problem is configured more than once: "
                        + problem.id().displayName());
            }
        }
        this.editions = List.copyOf(editions);
        this.problems = List.copyOf(problems);
        this.exclusions = Set.copyOf(exclusions);
    }

    /** Returns the included edition configurations. */
    public List<EditionPlan> editions() {
        return editions;
    }

    /** Returns the included individual problem configurations. */
    public List<ProblemPlan> problems() {
        return problems;
    }

    /** Returns problem identifiers excluded from the plan. */
    public Set<ProblemId> exclusions() {
        return exclusions;
    }
}
