package io.github.enchf.aoc.input;

import java.util.Objects;

/** Describes which input or inputs should be loaded for a puzzle. */
public sealed interface InputSelection
        permits InputSelection.Official, InputSelection.Sample, InputSelection.AllSamples, InputSelection.Custom {

    /** Selects the official input resource. */
    static Official official() {
        return new Official();
    }

    /** Selects one numbered sample resource. */
    static Sample sample(int sampleNumber) {
        return new Sample(sampleNumber);
    }

    /** Selects every numbered sample resource available for the puzzle. */
    static AllSamples allSamples() {
        return new AllSamples();
    }

    /** Supplies custom input content directly. */
    static Custom custom(String content) {
        return new Custom("custom", content);
    }

    /** Supplies custom input content with a caller-defined display name. */
    static Custom custom(String name, String content) {
        return new Custom(name, content);
    }

    /** Returns a short human-readable description of this selection. */
    String description();

    /** Selects the official input resource. */
    record Official() implements InputSelection {
        /** {@inheritDoc} */
        @Override
        public String description() {
            return "official input";
        }
    }

    /** Selects one numbered sample resource. */
    record Sample(int sampleNumber) implements InputSelection {
        /** Creates a sample selection. */
        public Sample {
            if (sampleNumber < 1 || sampleNumber > 99) {
                throw new IllegalArgumentException("Sample number must be between 1 and 99");
            }
        }

        /** {@inheritDoc} */
        @Override
        public String description() {
            return "sample " + sampleNumber;
        }
    }

    /** Selects every numbered sample resource available for the puzzle. */
    record AllSamples() implements InputSelection {
        /** {@inheritDoc} */
        @Override
        public String description() {
            return "all samples";
        }
    }

    /** Holds custom input content supplied directly by the caller. */
    record Custom(String name, String content) implements InputSelection {
        /** Creates a custom input selection. */
        public Custom {
            Objects.requireNonNull(name, "name must not be null");
            Objects.requireNonNull(content, "content must not be null");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Custom input name must not be blank");
            }
        }

        /** {@inheritDoc} */
        @Override
        public String description() {
            return "custom input '" + name + "'";
        }
    }
}
