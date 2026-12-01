# Day 03 – Control Flow + Maven

## 1. Topics Learned

### Java Control Flow

- **if / else:** Executes different blocks of code based on conditions.
- **switch:** Selects one block from multiple possible cases.
- **while loop:** Repeats code while a condition is true.
- **do-while loop:** Executes the code at least once before checking the condition.
- **for loop:** Repeats code for a specified number of iterations.
- **Enhanced for loop:** Iterates through arrays or collections easily.
- **break:** Terminates the current loop or switch.
- **continue:** Skips the current iteration and moves to the next one.
- **Labelled break:** Exits a specific outer loop.

### Maven Basics

- **Maven:** A build automation and dependency management tool for Java projects.
- **Project Structure:** Standard folder organization used by Maven.
- **POM (`pom.xml`):** Configuration file containing project details, dependencies, and build settings.
- **Project Coordinates:**
  - `groupId` – Identifies the organization or project group.
  - `artifactId` – Identifies the project name.
  - `version` – Specifies the project version.
- **Dependencies:** External libraries required by the project.
- **Dependency Scopes:** Define when dependencies are available (`compile`, `provided`, `runtime`, `test`).
- **Maven Lifecycle:** Defines the sequence of build phases.

### Maven Lifecycle

`validate → compile → test → package → install`

- **validate:** Checks project configuration.
- **compile:** Compiles source code.
- **test:** Runs test cases.
- **package:** Creates JAR or WAR.
- **install:** Stores the packaged artifact in the local Maven repository.
- **Profiles:** Allow different configurations for different environments, such as development and production.

## 2. Hands-on Practice

### ATM Simulator

Developed a console-based ATM application using Java control flow.

**Implementation:**
- Used a `do-while` loop to display the ATM menu repeatedly.
- Used `switch` to handle menu options.
- Implemented input validation for user entries.
- Allowed a maximum of 3 PIN attempts using a loop and `break`.
- Used `continue` for invalid input handling.
- Used an enhanced `for` loop to display a mini-statement.

### Maven Project Setup
- Converted the ATM Simulator into a Maven project.
- Created the standard Maven folder structure.
- Configured project details in `pom.xml`.
- Practiced Maven build commands.

**Build Command:**
```bash
mvn clean package
```

- `clean` – Removes previous build output.
- `package` – Compiles, tests, and packages the application.

### Maven Profiles
- Created `dev` and `prod` profiles.
- Configured a property that changes based on the active profile.
- Practiced activating profiles using Maven commands.

```bash
mvn clean package -Pdev
mvn clean package -Pprod
```

## 3. Key Takeaways
- Understood conditional statements and different loop types.
- Learned when to use `break`, `continue`, and labelled break.
- Understood Maven project structure and `pom.xml`.
- Learned dependency management and dependency scopes.
- Understood Maven build lifecycle and profiles.
- Practiced building a Java application using Maven.

## 4. Deliverables
- ATM Simulator Java application.
- Maven project with standard folder structure.
- `pom.xml` configuration.
- Development and production profiles.
- Successful `mvn clean package` execution.
- ATM menu output screenshot.
