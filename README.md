# Weekly Task Planner

![Seven-day planner with tasks marked across the week](assets/week-strip.svg)

Plan the week from your terminal. Give each task a day and a points estimate, group tasks into projects, and use the weekly plan to see what’s coming up.

[Project page](https://methylena.github.io/weekly-task-planner/) · [Get started](#get-started) · [Development](#development)

## Get started

Use JDK 25 and an IDE with Kotlin and Gradle support, such as IntelliJ IDEA. The included Gradle wrapper downloads Gradle on first use.

```sh
git clone https://github.com/methylena/weekly-task-planner.git
cd weekly-task-planner
```

Open the cloned folder in IntelliJ IDEA, select JDK 25 as the project SDK, and let Gradle finish importing. Open [Main.kt](src/main/kotlin/Main.kt) and run `main()`. The **WEEKLY PLANNER APP** menu opens in the Run console.

## Plan your first week

1. Choose **1 · Tasks**, then **1 · Add a task**. Enter the task details when prompted. Days run from **1** (Monday) to **7** (Sunday).
2. Return to the main menu with **0**. Choose **2 · Projects** to create a project, then **3 · Assign tasks to projects** to link your task to it.
3. Choose **4 · Reports**, then **1 · Weekly plan**. The reports menu also shows unfinished tasks, project progress, and points per project.
4. Back at the main menu, choose **20 · Save all data** before exiting. Next time, choose **21 · Load all data** to resume.

The console writes `tasks.json`, `projects.json`, and `links.json` in its working directory. Launch it from the same directory to load the same plan. The [persistence package](src/main/kotlin/persistence) also includes an XML serializer.

## Development

Run these commands from the repository root. The test task also generates the JaCoCo coverage report.

| Task | macOS / Linux | Windows PowerShell |
| --- | --- | --- |
| Run tests and generate coverage | `sh gradlew test` | `.\gradlew.bat test` |
| Check Kotlin style | `sh gradlew ktlintCheck` | `.\gradlew.bat ktlintCheck` |
| Generate API documentation | `sh gradlew dokkaGenerateHtml` | `.\gradlew.bat dokkaGenerateHtml` |
| Build the standard JAR | `sh gradlew jar` | `.\gradlew.bat jar` |

### Stack

| Area | Tools |
| --- | --- |
| Language and build | Kotlin/JVM, JDK 25, Gradle Kotlin DSL |
| Persistence | Jackson JSON and XML |
| Logging | Kotlin Logging, SLF4J Simple |
| Testing and coverage | Kotlin Test, JUnit Platform, JaCoCo |
| Style and API docs | ktlint, Dokka |
