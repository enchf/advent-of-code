package io.github.enchf.aoc.input;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputSelectionTest {
    @Test
    void createsOfficialAndAllSampleSelections() {
        assertEquals("official input", InputSelection.official().description());
        assertEquals("all samples", InputSelection.allSamples().description());
    }

    @Test
    void validatesSampleNumber() {
        assertEquals("sample 2", InputSelection.sample(2).description());
        assertThrows(IllegalArgumentException.class, () -> InputSelection.sample(0));
        assertThrows(IllegalArgumentException.class, () -> InputSelection.sample(100));
    }

    @Test
    void validatesCustomInput() {
        assertEquals("custom input 'stdin'", InputSelection.custom("stdin", "data").description());
        assertThrows(IllegalArgumentException.class, () -> InputSelection.custom(" ", "data"));
        assertThrows(NullPointerException.class, () -> InputSelection.custom("stdin", null));
    }
}
