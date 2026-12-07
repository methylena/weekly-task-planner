
This is Kotlin/Gradle weekly-task-planner console app with XML persistence and separate tasks/project services



**Stack**
**Language**: Kotlin

**Framework** / runtime: Kotlin/JVM 25 with Gradle

**Notable libraries**: Jackson XML/JSON, Kotlin Logging, SLF4J Simple

**Testing**: JUnit 5 via kotlin("test")

**Quality/reporting**: ktlint, JaCoCo, Dokka


**  How to run it**

Requires Java 25. Gradle is downloaded automatically by the included wrapper.

    bash
    git clone https://github.com/methylena/weekly-task-planner.git
    cd notes-app
    ./gradlew run
    
**On Windows:**
    
    PowerShell
    .\gradlew.bat run
    Run the test suite:

    bash
    ./gradlew test
    Build the executable fat JAR:

    bash
    ./gradlew jar
    java -jar build/libs/weekly-task-planner-1.0.jar
    Generate API documentation:

    bash
    ./gradlew dokkaGenerateHtml
