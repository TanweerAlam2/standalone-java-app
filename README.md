# Standalone Java Employee Management Application

A simple console-based Java application built with Java 21 and Maven. It does not use Spring Boot or require a database.

## Prerequisites
- JDK 21
- Apache Maven 3.8+

## Verify tools
```bash
java -version
javac -version
mvn -version
```

## Build
Run from the project root:
```bash
mvn clean package
```

## Run
```bash
java -jar target/standalone-java-app-1.0.0.jar
```

## Features
- Add an employee
- List employees
- Validate required fields
- Prevent duplicate employee IDs

## Project structure
```text
standalone-java-app/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    └── main/
        └── java/
            └── com/
                └── tanweer/
                    └── app/
                        ├── Main.java
                        ├── Employee.java
                        └── EmployeeService.java
```

Employee data is stored in memory and is cleared when the application exits.
