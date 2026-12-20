# Gym CRM System

A Spring Core-based application for managing trainees, trainers, and training sessions.

## Run

Start the Spring Core demo with Maven:

```powershell
mvn "exec:java" "-Dexec.mainClass=com.gym.crm.GymCrmApplication"
```

## Stop

This demo runs in the foreground. Stop it with `Ctrl+C` in the terminal.

## Tests

Run the complete test suite:

```powershell
mvn test
```

Generating a JaCoCo code coverage report:

```powershell
mvn clean test jacoco:report

The JaCoCo report is generated under `target/site/jacoco/index.html`.
