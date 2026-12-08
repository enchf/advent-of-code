# Advent of Code Runner

A JVM library for discovering and executing Advent of Code solutions written in Java, Kotlin, Scala, Groovy, Clojure, and other JVM languages.

## Run the four-language example

With JDK 17+ and Maven 3.9+, run the fictional 2099 edition from the repository root. The [examples project](examples/) uses project-local Maven settings to resolve the released CLI and compilers from Maven Central.

```sh
cd examples
./aoc list
./aoc run 2099 --sample 1
./aoc run 2099 --sample 1 --language java,kotlin
```

Each solver sums the numbers in its sample. Days 1 through 4 each print `42`, in Java, Scala, Kotlin, and Groovy respectively. The filtered run prints the Java and Kotlin answers.

## Add the dependency

```xml
<dependency>
    <groupId>io.github.enchf</groupId>
    <artifactId>advent-of-code</artifactId>
    <version>0.8.1</version> <!-- x-release-please-version -->
</dependency>
```

After the library is published to Maven Central, consumers can add it directly without installing it locally. To use the version in your checkout locally, run `mvn -Dgpg.skip install` at the repository root.

## Integrate the CLI into a solutions project

The following setup uses JDK 17+ and Maven 3.9+. The CLI dependency supplies the solver API, templates, and the `io.github.enchf.aoc.cli.AocCli` entry point. The launcher adds your compiled solutions and resources to its classpath.

### Set up Maven once

For Java, save this minimal `pom.xml` at the root of your solutions project. If you already have a Maven build that compiles your solutions, add just the CLI dependency.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>aoc-solutions</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <dependency>
            <groupId>io.github.enchf</groupId>
            <artifactId>advent-of-code-cli</artifactId>
            <version>0.8.1</version> <!-- x-release-please-version -->
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.14.1</version>
            </plugin>
        </plugins>
    </build>
</project>
```

For a project that compiles **Java, Kotlin, Scala, and Groovy** together, copy the [four-language Maven build](examples/pom.xml) as your `pom.xml`. It configures the compilers for `src/main/java`, `src/main/kotlin`, `src/main/scala`, and `src/main/groovy`.

With either build, copy the [aoc launcher](examples/aoc) beside the POM. Make it executable and set the solver package in a new project's `aoc.properties`:

```sh
chmod +x aoc
printf '%s\n' 'aoc.package=com.example.aoc' > aoc.properties
./aoc --help
```

### Create and run a first solution

```sh
./aoc new 2025 1 java --class CountLines
```

Open `src/main/java/com/example/aoc/CountLines.java` and replace the generated `solvePartOne` body with:

```java
return Long.toString(input.lines().count());
```

The generator has already created the resource directories. Write a two-line sample and run it:

```sh
printf 'alpha\nbeta\n' > src/main/resources/aoc/2025/day-01/samples/01.txt
./aoc list
./aoc run 2025 1 --sample 1
```

The result begins with `[java] 2025/01 sample-01 part 1: 2`. For the official input, fill `src/main/resources/aoc/2025/day-01/input.txt` and run `./aoc run 2025 1`. For the next puzzle, repeat `new` with its year, day, and language. The launcher recompiles your sources and copies input resources on each invocation.

The package is required for `new`, `list`, and `run`. Precedence is `--package`, then `AOC_PACKAGE`, then `aoc.package` in the working directory's `aoc.properties`. The CLI can show `--help` before a package is configured.

`new` writes directly to the selected package. The class name defaults to `DayDD`. Use `--class` to keep distinct solutions for the same day across editions in one package:

```sh
./aoc new 2022 1 java --class CalorieCounting
./aoc new 2023 1 java --class Trebuchet
```

With the configuration above, both classes go in `src/main/java/com/example/aoc/`. The generated `@AdventProblem` annotation sets each solver's edition and day. Inputs remain in their edition and day directories. Discovery includes existing classes in subpackages.

The same commands work in an IDE by running `io.github.enchf.aoc.cli.AocCli` with your solutions module's classpath. Run `./aoc run --help` for the options. By default the runner uses official input and runs every implemented part. The CLI returns 0 on success, 1 for discovery or execution failures, and 2 for invalid arguments.

### Show a puzzle description

Starting with CLI 0.8.0, `new` also creates an empty UTF-8 file named `description.md` beside the day's `input.txt`. After generating and implementing `CountLines` in the walkthrough above, add a statement, display it, and run the sample with the statement above the answer:

```sh
printf '# Count lines\n\nCount the lines in the input.\n' > src/main/resources/aoc/2025/day-01/description.md
./aoc show 2025 1
./aoc run 2025 1 --sample 1 --show-description
```

All implementations for that day share the file. Generating another solver preserves its contents. For an existing puzzle you can add the file by hand. `show` reads it directly from the solutions project, even before you have a solver or a configured package. It prints the Markdown as written. A missing or blank file produces an error with the expected path and exit code 1.

`./aoc run 2025 --sample 1 --show-description` prints each selected day's statement once, before that day's results across all languages and parts. If a statement is missing or blank, the CLI warns on stderr and continues. Solver results determine the run's exit code as usual.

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

The `input add` subcommand was added after 0.6.0. From the solutions project root, use `input add` with a year and day. The CLI creates missing directories, so you can add inputs before creating a solver or configuring its package.

```sh
./aoc input add 2026 1                              # create an empty official input
./aoc input add 2026 1 --from ~/Downloads/day01.txt # fill it from a file
./aoc input add 2026 1 --sample                     # create the first unused sample (01–99)
./aoc input add 2026 1 --sample 1 --from - < example.txt
./aoc run 2026 1 --sample 1
```

Use an explicit sample number to fill an empty file created by `new` or `input add`. Imports preserve the original bytes, including whitespace and line endings. If the destination already contains data, the command exits with an error and preserves its contents.

Inputs belong to the consuming project. The classpath loader looks for:

```text
src/main/resources/
└── aoc/
    └── 2025/
        └── day-01/
            ├── description.md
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
