# PracticeTester

A JavaFX application for creating and taking practice tests.

## Requirements

- **Java 17+** (project targets Java 21; runs on JDK 17–25)
- **Gradle** – use the included wrapper (`./gradlew`), no install needed

## Project structure

- `src/main/java` – Java source (main class: `com.charlesbaker.practicetester.PracticeTesterApp`)
- `src/main/resources` – Resources
  - `data/questions.txt` – Sample practice questions
  - `data/review_questions.txt` – Review questions (empty by default; created on first run if missing)

## How to run

```bash
./gradlew run
```

Opens the **Practice Tester** window. Close the window to exit.

## Build

```bash
./gradlew build
```

## Tech

- Java 21 (source/target)
- Gradle 9.1.0 (application plugin)
- JavaFX 21 (OpenJFX) via `org.openjfx.javafxplugin`
- Foojay toolchain resolver (optional JDK 21 auto-provisioning)
