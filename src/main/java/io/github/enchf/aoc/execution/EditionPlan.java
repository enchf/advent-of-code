package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputSelection;
import lombok.Builder;
import lombok.Singular;

import java.util.List;
import java.util.Set;

/** Defines default execution settings for all discovered problems in one edition. */
public final class EditionPlan {
    private final int year;
    private final Set<PuzzlePart> parts;
    private final List<InputSelection> inputs;

    /** Creates an edition plan. If no parts are specified, all supported parts are selected. */
    @Builder
    public EditionPlan(int year,
                       @Singular("part") Set<PuzzlePart> parts,
                       @Singular("input") List<InputSelection> inputs) {
        if (year < 2015) {
            throw new IllegalArgumentException("Edition year must be 2015 or later");
        }
        this.year = year;
        this.parts = Set.copyOf(parts);
        this.inputs = inputs.isEmpty() ? List.of(InputSelection.official()) : List.copyOf(inputs);
    }

    /** Returns the edition year. */
    public int year() {
        return year;
    }

    /** Returns explicitly selected parts, or an empty set to mean all supported parts. */
    public Set<PuzzlePart> parts() {
        return parts;
    }

    /** Returns selected inputs, defaulting to the official input. */
    public List<InputSelection> inputs() {
        return inputs;
    }

    /** Lombok-generated builder with convenience methods for common selections. */
    public static class EditionPlanBuilder {
        /** Selects every part supported by each discovered solver in the edition. */
        public EditionPlanBuilder allParts() {
            return clearParts();
        }

        /** Replaces previous input selections with only the official input. */
        public EditionPlanBuilder officialInput() {
            return clearInputs().input(InputSelection.official());
        }

        /** Replaces previous input selections with the official input and all samples. */
        public EditionPlanBuilder allInputs() {
            return clearInputs()
                    .input(InputSelection.official())
                    .input(InputSelection.allSamples());
        }
    }
}
