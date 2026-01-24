# KanCLI – Task Management Backend

KanCLI is a **task management backend** implementing a simple **Kanban-style workflow**.
It supports managing **users, projects, tasks, and tags**, as well as task state
transitions such as TODO, IN-PROGRESS, and DONE.

The application is built with **Java and Quarkus** and follows a **hexagonal architecture**.
It exposes a **HATEOAS-based REST API** and uses an **H2 in-memory database**, so no external
infrastructure is required for running or testing the system.

---
## Requirements

- **Java 21** (or the Java version configured in the project)
- **Maven 3.9+**

---

## Project Structure (Hexagonal Architecture)
```
src/main/java/de/thws/kancli/  
├── adapters/  
│ ├── in/api/               # Web controllers / API layer  
│ └── out/persistence/      # JPA entities / persistence adapters  
├── application/  
│ ├── domain/  
│ │ ├── models/             # Domain entities / value objects  
│ │ └── services/           # Domain services  
│ └── port/  
│ ├── in/                   # Use case interfaces (inbound ports)  
│ └── out/                  # Repository interfaces (outbound ports)
```

---
## How to Build and Run All Tests

To start the system and execute **all unit and integration tests**, change into the **project root directory** an run :

`mvn verify`

This command:
- Builds the application
- Starts the backend automatically
- Runs **all unit tests**
- Runs **all integration tests**
- Uses an **H2 in-memory database**

If `mvn verify` finishes without errors, the system works correctly and show:
`Tests run: 152, Failures: 0, Errors: 0, Skipped: 0

