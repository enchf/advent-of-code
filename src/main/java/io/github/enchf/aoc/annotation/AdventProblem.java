package io.github.enchf.aoc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Identifies a class as the solver for a specific Advent of Code puzzle.
 *
 * <p>The runner uses this runtime-retained annotation to associate a solver
 * class with its edition and day. A class may implement one or both part
 * solver interfaces.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdventProblem {
    /**
     * Returns the Advent of Code edition year for this puzzle.
     *
     * @return the edition year
     */
    int edition();

    /**
     * Returns the day number of this puzzle within the edition.
     *
     * @return the day number, from 1 to 25
     */
    int day();
}
