package com.enchf.aoc.execution;

import com.enchf.aoc.discovery.PuzzlePart;
import com.enchf.aoc.input.InputSelection;
import lombok.Builder;
import lombok.Singular;

import java.util.List;
import java.util.Set;

/** Defines execution settings for one specific Advent of Code problem. */
public final class ProblemPlan {
    private final ProblemId id;
    private final Set<PuzzlePart> parts;
    private final List<InputSelection> inputs;

    /** Creates a problem plan. Empty settings inherit edition settings or runner defaults. */
    @Builder
    public ProblemPlan(int edition,
                       int day,
                       @Singular("part") Set<PuzzlePart> parts,
                       @Singular("input") List<InputSelection> inputs) {
        this.id = new ProblemId(edition, day);
        this.parts = Set.copyOf(parts);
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
}
