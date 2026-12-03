package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.DiscoveryReport;
import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputSelection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Resolves a declarative run plan against the problem classes discovered at runtime. */
public final class RunPlanResolver {
    /**
     * Expands edition selections, applies per-problem overrides, and applies exclusions.
     *
     * @param plan declarative selection and execution settings
     * @param discoveryReport discovered problems and discovery diagnostics
     * @return the concrete requests to execute and any explicitly requested problems not found
     */
    public ResolvedRunPlan resolve(RunPlan plan, DiscoveryReport discoveryReport) {
        Objects.requireNonNull(plan, "plan must not be null");
        Objects.requireNonNull(discoveryReport, "discoveryReport must not be null");

        Map<Integer, EditionPlan> editionPlans = new HashMap<>();
        plan.editions().forEach(edition -> editionPlans.put(edition.year(), edition));
        Map<ProblemId, ProblemPlan> problemPlans = new HashMap<>();
        plan.problems().forEach(problem -> problemPlans.put(problem.id(), problem));

        List<ProblemExecutionRequest> requests = new ArrayList<>();
        Set<Integer> foundEditions = new HashSet<>();
        Set<ProblemId> foundProblems = new HashSet<>();

        for (ProblemDescriptor descriptor : discoveryReport.problems()) {
            ProblemId id = new ProblemId(descriptor.edition(), descriptor.day());
            foundEditions.add(id.edition());
            foundProblems.add(id);
            if (plan.exclusions().contains(id)) {
                continue;
            }

            ProblemPlan specificPlan = problemPlans.get(id);
            EditionPlan editionPlan = editionPlans.get(id.edition());
            if (specificPlan == null && editionPlan == null) {
                continue;
            }

            Set<PuzzlePart> parts;
            if (specificPlan != null && !specificPlan.parts().isEmpty()) {
                parts = specificPlan.parts();
            } else if (specificPlan != null && specificPlan.allParts()) {
                parts = descriptor.parts();
            } else if (editionPlan != null && !editionPlan.parts().isEmpty()) {
                parts = editionPlan.parts();
            } else {
                parts = descriptor.parts();
            }

            List<InputSelection> inputs;
            if (specificPlan != null && !specificPlan.inputs().isEmpty()) {
                inputs = specificPlan.inputs();
            } else if (editionPlan != null) {
                inputs = editionPlan.inputs();
            } else {
                inputs = List.of(InputSelection.official());
            }
            requests.add(new ProblemExecutionRequest(descriptor, parts, inputs));
        }

        List<ProblemId> missingProblems = plan.problems().stream()
                .map(ProblemPlan::id)
                .filter(id -> !foundProblems.contains(id) && !plan.exclusions().contains(id))
                .toList();
        List<Integer> editionsWithoutProblems = plan.editions().stream()
                .map(EditionPlan::year)
                .filter(year -> !foundEditions.contains(year))
                .sorted()
                .toList();

        return new ResolvedRunPlan(requests, missingProblems, editionsWithoutProblems);
    }
}
