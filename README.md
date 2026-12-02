# Advent of Code Runner

A JVM runner for discovering and executing Advent of Code solutions.

## Project structure

- `api`: public contracts for puzzle solutions.
- `annotation`: annotations that identify the edition and day.
- `discovery`: solution discovery with ClassGraph.
- `execution`: puzzle and part selection and execution.
- `input`: loading official inputs, samples, and custom inputs.
- `result`: execution results and events.
- `src/main/resources/aoc`: shared runner resources, if needed.

Solutions and their inputs will normally live in the project that consumes the library.

## Requirements

- JDK 17 or later
- Maven 3.9 or later

## Build

```sh
mvn package
```

## License

This project is licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) for details.
