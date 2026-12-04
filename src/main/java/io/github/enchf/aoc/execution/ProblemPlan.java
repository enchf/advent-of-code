package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputSelection;
import lombok.Builder;
import lombok.Singular;

import java.util.List;
import java.util.Set;

/** Defines execution settings for one specific Advent of Code problem. */
public final class ProblemPlan {
    private final ProblemId id;
    private final Set<PuzzlePart> parts;
    private final boolean allParts;
    private final List<InputSelection> inputs;

    /** Creates a problem plan. Empty settings inherit edition settings or runner defaults. */
    @Builder
    public ProblemPlan(int edition,
                       int day,
                       @Singular("part") Set<PuzzlePart> parts,
                       boolean useAllParts,
                       @Singular("input") List<InputSelection> inputs) {
        this.id = new ProblemId(edition, day);
        this.parts = Set.copyOf(parts);
        this.allParts = useAllParts;
        this.inputs = List.copyOf(inputs);
    }

    /** Returns the problem identifier. */
    public ProblemId id() {
        return id;
    }

    /** Returns explicitly selected parts, or an empty set to inherit the edition/default parts. */
    public Set<PuzzlePart> parts() {
        return parts;
    }

    /** Returns explicitly selected inputs, or an empty list to inherit edition/default inputs. */
    public List<InputSelection> inputs() {
        return inputs;
    }

    /** Returns whether this plan explicitly selects all parts, overriding edition defaults. */
    public boolean allParts() {
        return allParts;
    }

    /** Lombok-generated builder with convenience methods for common selections. */
    public static class ProblemPlanBuilder {
        /** Selects every part supported by this problem's solver. */
        public ProblemPlanBuilder allParts() {
            return useAllParts(true).clearParts();
        }

        /** Replaces previous input selections with only the official input. */
        public ProblemPlanBuilder officialInput() {
            return clearInputs().input(InputSelection.official());
        }

        /** Replaces previous input selections with the official input and all samples. */
        public ProblemPlanBuilder allInputs() {
            return clearInputs()
                    .input(InputSelection.official())
                    .input(InputSelection.allSamples());
        }
    }
}
