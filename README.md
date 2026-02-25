# PracticeTester

A JavaFX application for creating and taking practice tests.

## Requirements

- **Java 21**
- **Gradle** (or use the included wrapper)

## Project structure

- `src/main/java` – Java source (main class: `com.charlesbaker.practicetester.PracticeTesterApp`)
- `src/main/resources` – Resources
  - `data/questions.txt` – Sample practice questions
  - `data/review_questions.txt` – Review questions (empty by default; created on first run if missing)

## How to run

```bash
./gradlew run
```

If you don’t have the Gradle wrapper yet, generate it with:

```bash
gradle wrapper
```

Then run the app with `./gradlew run`.

## Build

```bash
./gradlew build
```

## Tech

- Java 21
- Gradle (application plugin)
- JavaFX (OpenJFX) via `org.openjfx.javafxplugin`
