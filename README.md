# Advent of Code Runner

A JVM library for discovering and executing Advent of Code solutions written in Java, Kotlin, Scala, Groovy, Clojure, and other JVM languages.

## Add the dependency

```xml
<dependency>
    <groupId>io.github.enchf</groupId>
    <artifactId>advent-of-code</artifactId>
    <version>0.6.0</version> <!-- x-release-please-version -->
</dependency>
```

After the library is published to Maven Central, consumers can add it directly without installing it locally. To use the version in your checkout locally, run `mvn -Dgpg.skip install` at the repository root.

## Run from the command line

In a Maven solutions project, use the CLI dependency to get both the Java API and the command-line entry point:

```xml
<dependency>
    <groupId>io.github.enchf</groupId>
    <artifactId>advent-of-code-cli</artifactId>
    <version>0.6.0</version> <!-- x-release-please-version -->
</dependency>
```

Copy the executable [aoc launcher](examples/aoc) next to your solutions project's `pom.xml`. It compiles your project and starts the CLI with its runtime classpath. Create an `aoc.properties` file beside your solutions project’s `pom.xml` and choose the exact package for your solver classes:

```properties
aoc.package=com.example.aoc
```

Then run:

```sh
./aoc new 2025 1 kotlin
./aoc list
./aoc run 2025 1 --sample 1
./aoc run 2025 1 --part 2
./aoc run 2025
```

Run `new YEAR DAY LANGUAGE` from the root of your solutions project. Choose `java`, `scala`, `kotlin`, or `groovy` and configure your build to compile that language. The CLI includes the templates. It creates a part-one solver under `src/main/<language>` and prepares `input.txt` and `samples/01.txt` under `src/main/resources/aoc/<year>/day-<DD>/`. Existing inputs are preserved. Implement the solver and fill in the sample before running it.

The package is required for `new`, `list`, and `run`. Precedence is `--package`, then `AOC_PACKAGE`, then `aoc.package` in the working directory's `aoc.properties`. The CLI can show `--help` before a package is configured.

`new` writes directly to the selected package. The class name defaults to `DayDD`. Use `--class` to keep distinct solutions for the same day across editions in one package:

```sh
./aoc new 2022 1 java --class CalorieCounting
./aoc new 2023 1 java --class Trebuchet
```

With the configuration above, both classes go in `src/main/java/com/example/aoc/`. The generated `@AdventProblem` annotation sets each solver's edition and day. Inputs remain in their edition and day directories. Discovery includes existing classes in subpackages.

The same commands work in an IDE by running `io.github.enchf.aoc.cli.AocCli` with your solutions module's classpath. Run `./aoc run --help` for the options. By default the runner uses official input and runs every implemented part. The CLI returns 0 on success, 1 for discovery or execution failures, and 2 for invalid arguments.

### Run the same puzzle in several languages

Give each implementation its own JVM class name in the package. The implementations share the same input files. For example, create two solvers for the same day, implement their methods, then select which to run:

```sh
./aoc new 2026 1 java   --class JavaDay01
./aoc new 2026 1 kotlin --class KotlinDay01

./aoc run 2026 1 --sample 1                         # both implementations
./aoc run 2026 1 --language kotlin --part 1          # Kotlin only
./aoc run 2026 --language java,kotlin                # filter the whole edition
```

`--language` accepts comma-separated values or repeated options. Each answer and solver failure includes its language, such as `[kotlin]`. Discovery reads the source filename recorded by the JVM compiler, including for solvers in dependency JARs. The four recognized languages are Java, Kotlin, Scala, and Groovy. Other source extensions and classes compiled without source filename metadata are grouped under `other` and included in an unfiltered run. Two solvers for the same edition, day, and language produce a discovery error.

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

An edition plan applies to every discovered puzzle in that edition. `.allParts()` selects every part implemented by each solver; `.officialInput()` replaces earlier input selections with only the official input; `.allInputs()` replaces them with the official input and every available sample. A problem plan overrides the edition's settings for that puzzle; omitted settings inherit the edition's settings. Exclusions are applied last. When no part is specified, the runner selects all parts implemented by the solver. If no input is specified, it uses the official input.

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
mvn -Dgpg.skip verify
```

This runs the unit tests and checks for at least 80% line coverage. Each module writes its JaCoCo report to `target/site/jacoco/index.html` inside its module directory.

## Publish releases to Maven Central

The project uses [Release Please](https://github.com/googleapis/release-please) to read Conventional Commit messages and prepare a release pull request. Commits such as `feat: add feature` request a minor release, `fix: correct behavior` requests a patch release, and `feat!: change public API` or a `BREAKING CHANGE:` footer requests a breaking release. Other commit types, such as `docs:` and `build:`, do not normally request a release. Release Please creates or updates a version and changelog pull request; merging it creates a GitHub release and tag. The same GitHub Actions run then signs and publishes the tagged version. The first run starts tracking commits after the release automation was added, so older commits are not released automatically.

Before enabling releases, configure these repository settings:

1. In the Central Portal, generate a user token for the verified `io.github.enchf` namespace.
2. In GitHub, add these repository **Actions secrets** under **Settings → Secrets and variables → Actions**:
   - `CENTRAL_TOKEN_USERNAME` and `CENTRAL_TOKEN_PASSWORD`: the two values from the Central user token.
   - `MAVEN_GPG_PRIVATE_KEY`: the ASCII-armored private signing key.
   - `MAVEN_GPG_PASSPHRASE`: that key's passphrase.
3. Under **Settings → Actions → General → Workflow permissions**, enable **Allow GitHub Actions to create and approve pull requests** so Release Please can open its release PR.

The workflow uses JDK 17, Maven's `central` server ID, and the GPG signing setup already declared in the POM. Central publication is automatic after the release PR is merged and the artifacts pass validation. Keep the token and private key only in GitHub secrets; never commit them.

For local publishing, place the Central user-token values in `~/.m2/settings.xml` under a server with ID `central`, and make the signing key available to GPG. Then run `mvn deploy`. This command publishes artifacts, so use it only for a version that has not already been released.

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
