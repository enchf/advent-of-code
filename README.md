# Advent of Code Runner

A JVM library for discovering and executing Advent of Code solutions written in Java, Kotlin, Scala, Groovy, Clojure, and other JVM languages.

## Add the dependency

```xml
<dependency>
    <groupId>io.github.enchf</groupId>
    <artifactId>advent-of-code</artifactId>
    <version>0.1.0</version>
</dependency>
```

After the library is published to Maven Central, consumers can add it directly without installing it locally. Until the first release is published, use `mvn install` for local development.

## Define a puzzle solver

A solver class uses `@AdventProblem` to identify its edition and day. Implement one or both part interfaces:

```java
package com.example.aoc;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;
import io.github.enchf.aoc.api.PartTwoSolver;

@AdventProblem(edition = 2025, day = 1)
public class Day01 implements PartOneSolver, PartTwoSolver {
    public Day01() { }

    @Override
    public String solvePartOne(String input) {
        return "part one answer";
    }

    @Override
    public String solvePartTwo(String input) {
        return "part two answer";
    }
}
```

The runner discovers classes in the packages you configure. Solvers must be concrete public classes with a public no-argument constructor.

## Provide input resources

Inputs belong to the consuming project. The classpath loader looks for:

```text
src/main/resources/
└── aoc/
    └── 2025/
        └── day-01/
            ├── input.txt
            └── samples/
                ├── 01.txt
                └── 02.txt
```

Use `InputSelection.official()` for `input.txt`, `InputSelection.sample(1)` for a numbered sample, and `InputSelection.allSamples()` to run every `NN.txt` sample found for the puzzle. Custom content can be passed directly with `InputSelection.custom("stdin", inputText)`.

## Build and run a plan

```java
import io.github.enchf.aoc.discovery.ProblemDiscovery;
import io.github.enchf.aoc.execution.EditionPlan;
import io.github.enchf.aoc.execution.ProblemId;
import io.github.enchf.aoc.execution.ProblemPlan;
import io.github.enchf.aoc.execution.ProblemRunner;
import io.github.enchf.aoc.execution.RunPlan;
import io.github.enchf.aoc.result.ExecutionStatus;
import io.github.enchf.aoc.input.ClasspathInputLoader;
import io.github.enchf.aoc.input.InputSelection;
import io.github.enchf.aoc.result.RunReport;


ProblemDiscovery discovery = ProblemDiscovery.builder()
        .packageName("com.example.aoc")
        .build();

ProblemRunner runner = new ProblemRunner(discovery, new ClasspathInputLoader());

RunPlan plan = RunPlan.builder()
        .includeEdition(EditionPlan.builder()
                .year(2025)
                .allParts()
                .allInputs()
                .build())
        .includeProblem(ProblemPlan.builder()
                .edition(2022)
                .day(3)
                .allParts()
                .allInputs()
                .build())
        .excludeProblem(new ProblemId(2025, 7))
        .build();

RunReport report = runner.run(plan);
```

An edition plan applies to every discovered puzzle in that edition. `.allParts()` selects every part implemented by each solver; `.allInputs()` replaces earlier selections with the official input and every available sample. A problem plan overrides the edition's settings for that puzzle; omitted settings inherit the edition's settings. Exclusions are applied last. When no part is specified, the runner selects all parts implemented by the solver. If no input is specified, it uses the official input.

## Read results

`RunReport` contains the discovery report, one result per problem and resolved input, run issues, and total duration. Each problem result contains per-part status, answer, duration, and any exception:

```java
for (var problemRun : report.results()) {
    System.out.printf("%d/%02d (%s)%n",
            problemRun.problem().edition(),
            problemRun.problem().day(),
            problemRun.input().name());

    for (var part : problemRun.parts()) {
        if (part.status() == ExecutionStatus.SUCCEEDED) {
            System.out.printf("  %s: %s%n", part.part(), part.answer());
        } else {
            System.out.printf("  %s failed: %s%n", part.part(), part.error().getMessage());
        }
    }
}

report.discoveryReport().issues().forEach(System.err::println);
report.issues().forEach(System.err::println);
```

For progress notifications during a run, pass a `RunListener` to `runner.run(plan, listener)`. The library returns structured results and does not print to the terminal itself.

## Build and coverage

- JDK 17 or later
- Maven 3.9 or later

```sh
mvn verify
```

This runs the unit tests and checks for at least 80% line coverage. The JaCoCo report is written to `target/site/jacoco/index.html`.

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
