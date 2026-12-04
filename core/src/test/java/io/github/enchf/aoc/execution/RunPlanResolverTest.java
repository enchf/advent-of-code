package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.DiscoveryReport;
import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputSelection;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RunPlanResolverTest {
    private final RunPlanResolver resolver = new RunPlanResolver();

    @Test
    void expandsEditionsAppliesProblemOverridesAndExclusions() {
        RunPlan plan = RunPlan.builder()
                .includeEdition(EditionPlan.builder().year(2025)
                        .part(PuzzlePart.ONE).input(InputSelection.sample(1)).build())
                .includeProblem(ProblemPlan.builder().edition(2025).day(2)
                        .part(PuzzlePart.TWO).input(InputSelection.custom("inline", "custom-data")).build())
                .excludeProblem(new ProblemId(2025, 3))
                .build();
        DiscoveryReport discovered = report(
                descriptor(2025, 1, PuzzlePart.ONE, PuzzlePart.TWO),
                descriptor(2025, 2, PuzzlePart.ONE, PuzzlePart.TWO),
                descriptor(2025, 3, PuzzlePart.ONE));

        ResolvedRunPlan resolved = resolver.resolve(plan, discovered);

        assertEquals(List.of(1, 2), resolved.problems().stream()
                .map(request -> request.problem().day()).toList());
        assertEquals(Set.of(PuzzlePart.ONE), resolved.problems().get(0).parts());
        assertEquals("sample 1", resolved.problems().get(0).inputs().get(0).description());
        assertEquals(Set.of(PuzzlePart.TWO), resolved.problems().get(1).parts());
        assertEquals("custom input 'inline'", resolved.problems().get(1).inputs().get(0).description());
    }

    @Test
    void usesSupportedPartsAndOfficialInputWhenNoExecutionDefaultsAreSpecified() {
        RunPlan plan = RunPlan.builder()
                .includeProblem(ProblemPlan.builder().edition(2024).day(4).build())
                .build();
        ResolvedRunPlan resolved = resolver.resolve(plan,
                report(descriptor(2024, 4, PuzzlePart.TWO)));

        assertEquals(Set.of(PuzzlePart.TWO), resolved.problems().get(0).parts());
        assertEquals("official input", resolved.problems().get(0).inputs().get(0).description());
    }

    @Test
    void allPartsOverridesEditionPartSelectionAndAllInputsReplacesPreviousInputs() {
        RunPlan plan = RunPlan.builder()
                .includeEdition(EditionPlan.builder().year(2025)
                        .part(PuzzlePart.ONE)
                        .input(InputSelection.sample(2))
                        .build())
                .includeProblem(ProblemPlan.builder().edition(2025).day(2)
                        .allParts()
                        .input(InputSelection.sample(1))
                        .allInputs()
                        .build())
                .build();
        ResolvedRunPlan resolved = resolver.resolve(plan,
                report(descriptor(2025, 2, PuzzlePart.ONE, PuzzlePart.TWO)));

        assertEquals(Set.of(PuzzlePart.ONE, PuzzlePart.TWO), resolved.problems().get(0).parts());
        assertEquals(List.of("official input", "all samples"), resolved.problems().get(0).inputs()
                .stream().map(InputSelection::description).toList());
    }

    @Test
    void editionConvenienceMethodsSelectAllPartsAndInputs() {
        EditionPlan edition = EditionPlan.builder().year(2025)
                .part(PuzzlePart.ONE)
                .input(InputSelection.sample(1))
                .allParts()
                .allInputs()
                .build();

        assertEquals(Set.of(), edition.parts());
        assertEquals(List.of("official input", "all samples"), edition.inputs()
                .stream().map(InputSelection::description).toList());
    }

    @Test
    void reportsExplicitProblemsAndEditionsThatWereNotDiscovered() {
        RunPlan plan = RunPlan.builder()
                .includeEdition(EditionPlan.builder().year(2030).build())
                .includeProblem(ProblemPlan.builder().edition(2024).day(8).build())
                .build();
        ResolvedRunPlan resolved = resolver.resolve(plan, report(descriptor(2024, 1, PuzzlePart.ONE)));

        assertEquals(List.of(new ProblemId(2024, 8)), resolved.missingProblems());
        assertEquals(List.of(2030), resolved.editionsWithoutProblems());
    }

    @Test
    void rejectsDuplicateEditionAndProblemConfigurations() {
        assertThrows(IllegalArgumentException.class, () -> RunPlan.builder()
                .includeEdition(EditionPlan.builder().year(2025).build())
                .includeEdition(EditionPlan.builder().year(2025).build())
                .build());
        assertThrows(IllegalArgumentException.class, () -> RunPlan.builder()
                .includeProblem(ProblemPlan.builder().edition(2025).day(1).build())
                .includeProblem(ProblemPlan.builder().edition(2025).day(1).build())
                .build());
    }

    private static DiscoveryReport report(ProblemDescriptor... problems) {
        return new DiscoveryReport(List.of(problems), List.of());
    }

    private static ProblemDescriptor descriptor(int year, int day, PuzzlePart... parts) {
        return new ProblemDescriptor(year, day, Object.class, Set.of(parts));
    }
}
