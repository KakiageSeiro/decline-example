# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Scala 3 project using the Decline library (v2.5.0) for command-line argument parsing. Decline provides a composable, type-safe approach to building CLI applications using Cats.

## Build Commands

```bash
# Compile the project
sbt compile

# Run the application
sbt run

# Run with arguments
sbt "run --target Alice"
sbt "run --quiet"

# Create a runnable JAR
sbt assembly  # (if assembly plugin is configured)

# Launch the SBT console
sbt console

# Clean build artifacts
sbt clean

# Run all tests
sbt test

# Run a specific test
sbt "testOnly HelloWorldSpec"

# Run tests continuously (re-run on file changes)
sbt ~test
```

## Project Configuration

- **Scala Version**: 3.7.4
- **SBT Version**: 1.11.7
- **Build Tool**: SBT (Simple Build Tool)
- **Key Dependencies**:
  - Decline 2.5.0 for CLI parsing
  - ScalaTest 3.2.19 for testing (FreeSpec style)

## Architecture

The project uses Decline's `CommandApp` base class for creating CLI applications. Decline uses a composable approach where:

- `Opts` builders define individual command-line options and flags
- Options are combined using applicative syntax (`.mapN`)
- Cats syntax is available via `cats.syntax.all.*`

Key patterns:
- `Opts.option[T]` for options that take values
- `Opts.flag` for boolean flags
- `.withDefault()` to provide default values
- `.orFalse` for flags that default to false
- `.mapN` to combine multiple options into the main logic

### Testability Pattern

The code is structured to separate concerns for testability:

- **HelloWorldLogic object**: Contains testable business logic
  - Option definitions (`userOpt`, `quietOpt`, `linesOpt`)
  - Pure function `generateOutput()` that returns `List[String]` instead of performing side effects
- **HelloWorld object**: Thin wrapper that extends `CommandApp`
  - Imports from `HelloWorldLogic`
  - Handles side effects (println)

This separation allows testing the logic without running the CLI application itself.
