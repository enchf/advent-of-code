package io.github.enchf.aoc.input;

import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.discovery.PuzzlePart;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClasspathInputLoaderTest {
    private final ClasspathInputLoader loader = new ClasspathInputLoader();
    private final ProblemDescriptor problem = new ProblemDescriptor(
            2025, 1, Object.class, Set.of(PuzzlePart.ONE));

    @Test
    void loadsOfficialInputAndPreservesTrailingNewline() {
        PuzzleInput input = loader.load(problem, InputSelection.official()).get(0);
        assertEquals(InputKind.OFFICIAL, input.kind());
        assertEquals("official", input.name());
        assertEquals("official-fixture\n", input.content());
    }

    @Test
    void loadsOneSampleAndAllSamplesInNumericOrder() {
        PuzzleInput single = loader.load(problem, InputSelection.sample(2)).get(0);
        assertEquals("sample-02", single.name());
        assertEquals("sample-two\n", single.content());

        List<PuzzleInput> all = loader.load(problem, InputSelection.allSamples());
        assertEquals(List.of("sample-01", "sample-02"), all.stream().map(PuzzleInput::name).toList());
        assertEquals(List.of("sample-one\n", "sample-two\n"), all.stream().map(PuzzleInput::content).toList());
    }

    @Test
    void loadsAllSamplesFromTheConfiguredClassLoader(@TempDir Path resources) throws IOException {
        Path samples = Files.createDirectories(resources.resolve("aoc/2031/day-07/samples"));
        Files.writeString(samples.resolve("01.txt"), "isolated-one\n");
        Files.writeString(samples.resolve("02.txt"), "isolated-two\n");
        ProblemDescriptor isolated = new ProblemDescriptor(2031, 7, Object.class, Set.of(PuzzlePart.ONE));

        try (URLClassLoader classLoader = new URLClassLoader(new URL[] {resources.toUri().toURL()}, null)) {
            var isolatedLoader = new ClasspathInputLoader(classLoader);
            assertEquals("isolated-one\n", isolatedLoader.load(isolated, InputSelection.sample(1)).get(0).content());

            List<PuzzleInput> all = isolatedLoader.load(isolated, InputSelection.allSamples());
            assertEquals(List.of("sample-01", "sample-02"), all.stream().map(PuzzleInput::name).toList());
            assertEquals(List.of("isolated-one\n", "isolated-two\n"), all.stream().map(PuzzleInput::content).toList());
        }
    }

    @Test
    void resolvesCustomInputWithoutLookingForAResource() {
        PuzzleInput input = loader.load(problem, InputSelection.custom("inline", "custom-data")).get(0);
        assertEquals(InputKind.CUSTOM, input.kind());
        assertEquals("inline", input.name());
        assertEquals("custom-data", input.content());
    }

    @Test
    void reportsMissingOfficialAndSampleResources() {
        ProblemDescriptor missing = new ProblemDescriptor(2025, 2, Object.class, Set.of(PuzzlePart.ONE));
        assertThrows(InputLoadException.class, () -> loader.load(missing, InputSelection.official()));
        assertThrows(InputLoadException.class, () -> loader.load(missing, InputSelection.sample(1)));
        assertThrows(InputLoadException.class, () -> loader.load(missing, InputSelection.allSamples()));
    }
}
