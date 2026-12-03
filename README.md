# Advent of Code Runner

A JVM library for discovering and executing Advent of Code solutions written in Java, Kotlin, Scala, Groovy, Clojure, and other JVM languages.

## Add the dependency

```xml
<dependency>
    <groupId>com.enchf</groupId>
    <artifactId>advent-of-code</artifactId>
    <version>0.1.0</version>
</dependency>
```

For local development, install the library into your Maven repository with `mvn install` before adding it to a consumer project.

## Define a puzzle solver

A solver class uses `@AdventProblem` to identify its edition and day. Implement one or both part interfaces:

```java
package com.example.aoc;

import com.enchf.aoc.annotation.AdventProblem;
import com.enchf.aoc.api.PartOneSolver;
import com.enchf.aoc.api.PartTwoSolver;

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
import com.enchf.aoc.discovery.PuzzlePart;
import com.enchf.aoc.discovery.ProblemDiscovery;
import com.enchf.aoc.execution.EditionPlan;
import com.enchf.aoc.execution.ProblemId;
import com.enchf.aoc.execution.ProblemPlan;
import com.enchf.aoc.execution.ProblemRunner;
import com.enchf.aoc.execution.RunPlan;
import com.enchf.aoc.result.ExecutionStatus;
import com.enchf.aoc.input.ClasspathInputLoader;
import com.enchf.aoc.input.InputSelection;
import com.enchf.aoc.result.RunReport;

import static com.enchf.aoc.discovery.PuzzlePart.ONE;
import static com.enchf.aoc.discovery.PuzzlePart.TWO;

ProblemDiscovery discovery = ProblemDiscovery.builder()
        .packageName("com.example.aoc")
        .build();

ProblemRunner runner = new ProblemRunner(discovery, new ClasspathInputLoader());

RunPlan plan = RunPlan.builder()
        .includeEdition(EditionPlan.builder()
                .year(2025)
                .part(ONE)
                .part(TWO)
                .input(InputSelection.official())
                .input(InputSelection.allSamples())
                .build())
        .includeProblem(ProblemPlan.builder()
                .edition(2022)
                .day(3)
                .part(ONE)
                .input(InputSelection.sample(1))
                .build())
        .excludeProblem(new ProblemId(2025, 7))
        .build();

RunReport report = runner.run(plan);
```

An edition plan applies to every discovered puzzle in that edition. A problem plan overrides the edition's settings for that puzzle; omitted settings inherit the edition's settings. Exclusions are applied last. When no part is specified, the runner selects all parts implemented by the solver. If no input is specified, it uses the official input.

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
