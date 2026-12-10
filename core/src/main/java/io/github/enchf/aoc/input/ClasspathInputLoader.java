package io.github.enchf.aoc.input;

import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.Resource;
import io.github.classgraph.ResourceList;
import io.github.classgraph.ScanResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Loads puzzle inputs from classpath resources under {@code aoc/{year}/day-{DD}/}. */
public final class ClasspathInputLoader implements InputLoader {
    private static final Pattern SAMPLE_FILENAME = Pattern.compile("(\\d{2})\\.txt");

    private final ClassLoader classLoader;

    /** Creates a loader using the current thread's context classloader. */
    public ClasspathInputLoader() {
        this(Optional.ofNullable(Thread.currentThread().getContextClassLoader())
                .orElseGet(ClasspathInputLoader.class::getClassLoader));
    }

    /** Creates a loader using the specified classloader. */
    public ClasspathInputLoader(ClassLoader classLoader) {
        this.classLoader = Objects.requireNonNull(classLoader, "classLoader must not be null");
    }

    /** {@inheritDoc} */
    @Override
    public List<PuzzleInput> load(ProblemDescriptor problem, InputSelection selection) {
        Objects.requireNonNull(problem, "problem must not be null");
        Objects.requireNonNull(selection, "selection must not be null");

        if (selection instanceof InputSelection.Official) {
            return List.of(readResource(officialPath(problem), InputKind.OFFICIAL, "official"));
        }
        if (selection instanceof InputSelection.Sample sample) {
            String name = sampleName(sample.sampleNumber());
            return List.of(readResource(samplePath(problem, sample.sampleNumber()), InputKind.SAMPLE, name));
        }
        if (selection instanceof InputSelection.AllSamples) {
            return loadAllSamples(problem);
        }
        if (selection instanceof InputSelection.Custom custom) {
            return List.of(new PuzzleInput(InputKind.CUSTOM, custom.name(), custom.content()));
        }
        throw new IllegalArgumentException("Unsupported input selection: " + selection.getClass().getName());
    }

    private PuzzleInput readResource(String path, InputKind kind, String name) {
        try (InputStream inputStream = classLoader.getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new InputLoadException("Input resource was not found: " + path);
            }
            return new PuzzleInput(kind, name, new String(inputStream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new InputLoadException("Could not read input resource: " + path, exception);
        }
    }

    private List<PuzzleInput> loadAllSamples(ProblemDescriptor problem) {
        String samplesRoot = puzzleRoot(problem) + "/samples";
        String wildcard = samplesRoot + "/*.txt";
        Map<Integer, PuzzleInput> samples = new TreeMap<>();

        // Include the configured classloader, as single-resource lookups do.
        try (ScanResult scanResult = new ClassGraph()
                .enableClassLoaders(classLoader)
                .enableClasspath()
                .enableNonSystemModules()
                .acceptPaths(samplesRoot)
                .scan();
             ResourceList resources = scanResult.getResourcesMatchingWildcard(wildcard)) {
            List<Resource> orderedResources = resources.stream()
                    .sorted(Comparator.comparing(Resource::getPath))
                    .toList();
            for (Resource resource : orderedResources) {
                String path = resource.getPath();
                String filename = path.substring(path.lastIndexOf('/') + 1);
                Matcher matcher = SAMPLE_FILENAME.matcher(filename);
                if (!matcher.matches()) {
                    continue;
                }

                int sampleNumber = Integer.parseInt(matcher.group(1));
                try {
                    PuzzleInput previous = samples.putIfAbsent(sampleNumber,
                            new PuzzleInput(InputKind.SAMPLE, sampleName(sampleNumber), resource.loadAsString()));
                    if (previous != null) {
                        throw new InputLoadException("More than one sample resource was found for "
                                + problem.edition() + "/" + problem.day() + ": " + filename);
                    }
                } catch (IOException exception) {
                    throw new InputLoadException("Could not read sample resource: " + path, exception);
                }
            }
        }

        if (samples.isEmpty()) {
            throw new InputLoadException("No sample input resources were found for "
                    + problem.edition() + "/" + problem.day());
        }
        return List.copyOf(samples.values());
    }

    private static String officialPath(ProblemDescriptor problem) {
        return puzzleRoot(problem) + "/input.txt";
    }

    private static String samplePath(ProblemDescriptor problem, int sampleNumber) {
        return puzzleRoot(problem) + "/samples/" + String.format(Locale.ROOT, "%02d", sampleNumber) + ".txt";
    }

    private static String puzzleRoot(ProblemDescriptor problem) {
        return "aoc/" + problem.edition() + "/day-" + String.format(Locale.ROOT, "%02d", problem.day());
    }

    private static String sampleName(int sampleNumber) {
        return "sample-" + String.format(Locale.ROOT, "%02d", sampleNumber);
    }
}
