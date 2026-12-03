# Advent of Code Runner

A JVM runner for discovering and executing Advent of Code solutions.

## Project structure

- `api`: public contracts for puzzle solutions.
- `annotation`: annotations that identify the edition and day.
- `discovery`: solution discovery with ClassGraph.
- `execution`: run plans, plan resolution, orchestration, and progress listeners.
- `input`: official, sample, and custom input selection and loading.
- `result`: immutable part, problem, and run reports.

Solutions and their inputs will normally live in the project that consumes the library. The classpath input loader looks for resources at:

```text
aoc/{year}/day-{DD}/input.txt
aoc/{year}/day-{DD}/samples/{NN}.txt
```

For example, the official input for 2025 day 1 is `aoc/2025/day-01/input.txt`, and its first sample is `aoc/2025/day-01/samples/01.txt`.

## Requirements

- JDK 17 or later
- Maven 3.9 or later

## Build

```sh
mvn package
```

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
