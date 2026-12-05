package io.github.enchf.aoc.discovery;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;
import io.github.enchf.aoc.api.PartTwoSolver;
import io.github.enchf.aoc.fixture.ClassGraphProblemFixture;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProblemDiscoveryTest {
    @Test
    void discoversAndSortsValidClassesAndRecordsImplementedParts() {
        DiscoveryReport report = discovery(PartTwoOnly.class, BothParts.class).discover();

        assertEquals(List.of(2024, 2025), report.problems().stream().map(ProblemDescriptor::edition).toList());
        assertEquals(Set.of(PuzzlePart.ONE), report.problems().get(0).parts());
        assertEquals(Set.of(PuzzlePart.ONE, PuzzlePart.TWO), report.problems().get(1).parts());
        assertTrue(report.issues().isEmpty());
    }

    @Test
    void reportsInvalidSolverClassesWithoutLosingValidOnes() {
        DiscoveryReport report = discovery(
                BothParts.class,
                AbstractSolver.class,
                NoPartSolver.class,
                PrivateConstructorSolver.class,
                NotAnnotated.class,
                InvalidEdition.class).discover();

        assertEquals(1, report.problems().size());
        assertEquals(5, report.issues().size());
    }

    @Test
    void reportsBothClassesForDuplicateEditionAndDayAndOmitsThem() {
        DiscoveryReport report = discovery(DuplicateOne.class, DuplicateTwo.class, BothParts.class).discover();

        assertEquals(1, report.problems().size());
        assertEquals(1, report.issues().size());
        assertEquals(List.of(DuplicateOne.class.getName(), DuplicateTwo.class.getName()),
                report.issues().get(0).classNames());
    }

    @Test
    void classGraphStrategyFindsAnnotatedClassesInTheRequestedPackage() {
        DiscoveryOutcome<Class<?>> outcome = new ClassGraphDiscoveryStrategy()
                .findCandidates(Set.of("io.github.enchf.aoc.fixture"));

        assertEquals(List.of(ClassGraphProblemFixture.class), outcome.items());
        assertTrue(outcome.issues().isEmpty());
    }

    @Test
    void keepsImplementationsForDifferentLanguagesAndRejectsOnlySameLanguageDuplicates() {
        var java = new DiscoveryStrategy.Candidate(DuplicateOne.class, SolverLanguage.JAVA);
        var kotlin = new DiscoveryStrategy.Candidate(DuplicateTwo.class, SolverLanguage.KOTLIN);
        var anotherJava = new DiscoveryStrategy.Candidate(DuplicateThree.class, SolverLanguage.JAVA);
        var both = implementations(List.of(kotlin, java), Set.of()).discover();
        assertTrue(both.issues().isEmpty());
        assertEquals(List.of(SolverLanguage.JAVA, SolverLanguage.KOTLIN),
                both.problems().stream().map(ProblemDescriptor::language).toList());

        var candidates = List.of(java, kotlin, anotherJava);
        var all = implementations(candidates, Set.of()).discover();
        assertEquals(List.of(kotlin.type()), all.problems().stream().map(ProblemDescriptor::solverClass).toList());
        assertEquals(1, all.issues().size());
        assertTrue(all.issues().get(0).message().contains("[java]"));
        var selected = implementations(candidates, Set.of(SolverLanguage.KOTLIN)).discover();
        assertEquals(all.problems(), selected.problems());
        assertTrue(selected.issues().isEmpty());
    }

    private static ProblemDiscovery implementations(List<DiscoveryStrategy.Candidate> candidates,
                                                   Set<SolverLanguage> languages) {
        var strategy = new DiscoveryStrategy() {
            public DiscoveryOutcome<Class<?>> findCandidates(Set<String> packages) {
                return new DiscoveryOutcome<>(candidates.stream().map(Candidate::type).toList(), List.of());
            }

            public DiscoveryOutcome<Candidate> findSolverCandidates(Set<String> packages, Set<SolverLanguage> filter) {
                return new DiscoveryOutcome<>(candidates, List.of());
            }
        };
        return ProblemDiscovery.builder().packageName("example").strategy(strategy).languages(languages).build();
    }

    private static ProblemDiscovery discovery(Class<?>... classes) {
        return ProblemDiscovery.builder()
                .packageName("io.github.enchf.aoc.discovery")
                .strategy(packages -> new DiscoveryOutcome<>(List.of(classes), List.of()))
                .build();
    }

    @AdventProblem(edition = 2025, day = 2)
    public static class BothParts implements PartOneSolver, PartTwoSolver {
        public BothParts() { }
        public String solvePartOne(String input) { return input; }
        public String solvePartTwo(String input) { return input; }
    }

    @AdventProblem(edition = 2024, day = 1)
    public static class PartTwoOnly implements PartOneSolver {
        public PartTwoOnly() { }
        public String solvePartOne(String input) { return input; }
    }

    @AdventProblem(edition = 2023, day = 1)
    public abstract static class AbstractSolver implements PartOneSolver {
        public String solvePartOne(String input) { return input; }
    }

    @AdventProblem(edition = 2023, day = 2)
    public static class NoPartSolver {
        public NoPartSolver() { }
    }

    @AdventProblem(edition = 2023, day = 3)
    public static class PrivateConstructorSolver implements PartOneSolver {
        private PrivateConstructorSolver() { }
        public String solvePartOne(String input) { return input; }
    }

    public static class NotAnnotated implements PartOneSolver {
        public NotAnnotated() { }
        public String solvePartOne(String input) { return input; }
    }

    @AdventProblem(edition = 2014, day = 1)
    public static class InvalidEdition implements PartOneSolver {
        public InvalidEdition() { }
        public String solvePartOne(String input) { return input; }
    }

    @AdventProblem(edition = 2024, day = 9)
    public static class DuplicateThree implements PartOneSolver {
        public String solvePartOne(String input) { return input; }
    }

    @AdventProblem(edition = 2024, day = 9)
    public static class DuplicateOne implements PartOneSolver {
        public DuplicateOne() { }
        public String solvePartOne(String input) { return input; }
    }

    @AdventProblem(edition = 2024, day = 9)
    public static class DuplicateTwo implements PartOneSolver {
        public DuplicateTwo() { }
        public String solvePartOne(String input) { return input; }
    }
}
