# KanCLI: Parallelized Task Breakdown

## Team Assignments
- **Developer A (Anna)**: Domain + Use Cases
- **Developer B (Daniel)**: Persistence Layer
- **Developer C (Emma)**: API Layer + Infrastructure

---

## Project Summary

**KanCLI** is a terminal-based Kanban board backend that lets teams organize tasks across projects, assign work, and track progress through workflow states. The system follows hexagonal architecture with strict REST/HATEOAS principles.

### Key Technical Requirements (from Portfolio 03)
- Hexagonal software architecture with domain, API, and persistence components
- REST API with filtering, paging, and caching
- HATEOAS (Hypermedia as the Engine of Application State)
- Unit tests for business logic + Integration tests for API
- Docker integration for `mvn verify`
- At least 1-to-n relationship between entities

### Domain Entities (from Portfolio 01)
- **User**: username, email, password_hash, createdAt
- **Project**: name, description, createdAt (many-to-many with User)
- **Task**: title, description, state, category, projectId, assignedUserId, createdAt, updatedAt
- **Tag**: name (many-to-many with Task)
- **TaskState**: TODO, IN_PROGRESS, DONE
- **TaskCategory**: BUG, FEATURE, IMPROVEMENT, RESEARCH

---

## Overview: Work Streams

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        PHASE 0: FOUNDATION (ALL)                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │   Scaffold   │  │ Value Objects│  │  Port In     │  │  Port Out    │     │
│  │   (Anyone)   │→ │  & Enums (A) │→ │  Interfaces  │→ │  Interfaces  │     │
│  └──────────────┘  └──────────────┘  │    (A)       │  │    (B)       │     │
│                                      └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────────────────────┘
                                        ↓
┌─────────────────────────────────────────────────────────────────────────────┐
│                    PHASE 1: PARALLEL DEVELOPMENT                            │
│                                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐              │
│  │   STREAM A      │  │   STREAM B      │  │   STREAM C      │              │
│  │   (Anna)        │  │   (Daniel)      │  │   (Emma)        │              │
│  │                 │  │                 │  │                 │              │
│  │ Domain Services │  │ JPA Entities    │  │ HATEOAS Base    │              │
│  │ Use Case Impl   │  │ Repositories    │  │ Error Handling  │              │
│  │ Business Logic  │  │ Entity Mappers  │  │ Pagination      │              │
│  │ Unit Tests      │  │ Testcontainers  │  │ Caching         │              │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘              │
└─────────────────────────────────────────────────────────────────────────────┘
                                        ↓
┌─────────────────────────────────────────────────────────────────────────────┐
│                    PHASE 2: INTEGRATION (ALL)                               │
│  ┌────────────────────────────────────────────────────────────────────┐     │
│  │ API Controllers + Integration Tests + Docker + Documentation       │     │
│  └────────────────────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## PHASE 0: FOUNDATION

> **Timeline**: Complete before Dec 24  
> **Goal**: Establish all contracts (interfaces) so parallel development can begin

---

### TASK F-1: Project Scaffolding & Build Configuration
**Assignee**: First available (then shared)  
**Blocking**: All other tasks  
**Estimated Time**: 3-4 hours

#### Objective
Set up the Maven project structure following hexagonal architecture conventions with MySQL database and Testcontainers for integration testing.

#### Package Structure
```
src/main/java/de/thws/kancli/
├── adapters/
│   ├── in/
│   │   └── api/
│   │       ├── controllers/      # REST endpoints
│   │       ├── dto/              # Request/Response DTOs
│   │       ├── mappers/          # Domain ↔ DTO mappers
│   │       └── exception/        # Exception handlers
│   └── out/
│       └── persistence/
│           ├── entities/         # JPA entities
│           ├── repositories/     # Repository implementations
│           └── mappers/          # Domain ↔ Entity mappers
├── application/
│   ├── domain/
│   │   ├── model/               # Domain entities & value objects
│   │   └── service/             # Domain services (use case impl)
│   └── port/
│       ├── in/                  # Inbound ports (use case interfaces)
│       └── out/                 # Outbound ports (repository interfaces)
└── KanCliApplication.java       # Main class (if needed)

src/main/resources/
├── application.properties
└── import.sql                   # Initial data seeding

src/test/java/de/thws/kancli/
├── unit/                        # Unit tests (*Test.java)
│   ├── domain/
│   └── persistence/
└── integration/                 # Integration tests (*IT.java)

src/test/docker/
├── Dockerfile
└── docker-compose.yml
```

#### Required Changes to pom.xml

```xml
<!-- ADD Testcontainers for MySQL integration testing -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-test-h2</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>mysql</artifactId>
    <version>1.19.8</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>1.19.8</version>
    <scope>test</scope>
</dependency>

<!-- ADD Argon2 for password hashing -->
<dependency>
    <groupId>de.mkammerer</groupId>
    <artifactId>argon2-jvm</artifactId>
    <version>2.11</version>
</dependency>

<!-- EXISTING dependencies to keep:
     - quarkus-jdbc-mysql (already present)
     - quarkus-hibernate-orm-panache
     - quarkus-resteasy-jackson
     - rest-assured (test scope)
     - modelmapper
     - javafaker (test scope)
-->
```

#### application.properties (Development)
```properties
# Database - MySQL
quarkus.datasource.db-kind=mysql
quarkus.datasource.jdbc.url=jdbc:mysql://localhost:3306/kancli
quarkus.datasource.username=kancli
quarkus.datasource.password=kancli

# Hibernate
quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.hibernate-orm.log.sql=true
quarkus.hibernate-orm.sql-load-script=import.sql

# Jackson
quarkus.jackson.fail-on-unknown-properties=false

# HTTP
quarkus.http.port=8080
```

#### application.properties (Test Profile)
Create `src/test/resources/application.properties`:
```properties
# Test profile uses Testcontainers MySQL
%test.quarkus.datasource.db-kind=mysql
%test.quarkus.datasource.jdbc.url=jdbc:tc:mysql:8.0:///kancli_test
%test.quarkus.datasource.username=test
%test.quarkus.datasource.password=test
%test.quarkus.hibernate-orm.database.generation=drop-and-create
%test.quarkus.hibernate-orm.sql-load-script=import.sql
```

#### docker-compose.yml for Development
Create `src/test/docker/docker-compose.yml`:
```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    container_name: kancli-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: kancli
      MYSQL_USER: kancli
      MYSQL_PASSWORD: kancli
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  mysql_data:
```

#### Definition of Done
- [ ] `mvn compile` succeeds
- [ ] `mvn test` runs (even with 0 tests initially)
- [ ] Package structure created with placeholder README in each directory
- [ ] application.properties configured for MySQL
- [ ] docker-compose.yml for local MySQL development
- [ ] Testcontainers dependency added for integration tests
- [ ] Empty import.sql created
- [ ] .gitignore includes: target/, *.iml, .idea/, *.class

---

### TASK F-2: Domain Value Objects & Enums
**Assignee**: Anna  
**Depends On**: F-1  
**Estimated Time**: 2-3 hours

#### Objective
Create immutable value objects and enums. These are pure Java with NO framework dependencies.

#### Files to Create

**`model/UserId.java`**
```java
package de.thws.kancli.application.domain.model;

import java.util.Objects;

public record UserId(Long value) {
    public UserId {
        Objects.requireNonNull(value, "UserId cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("UserId must be positive");
        }
    }
    
    public static UserId of(Long value) {
        return new UserId(value);
    }
}
```

**`model/ProjectId.java`** - Same pattern as UserId

**`model/TaskId.java`** - Same pattern as UserId

**`model/TagId.java`** - Same pattern as UserId

**`model/TaskState.java`**
```java
package de.thws.kancli.application.domain.model;

public enum TaskState {
    TODO,
    IN_PROGRESS,
    DONE
}
```

**`model/TaskCategory.java`**
```java
package de.thws.kancli.application.domain.model;

public enum TaskCategory {
    BUG,
    FEATURE,
    IMPROVEMENT,
    RESEARCH
}
```

#### Unit Tests Required
- `UserIdTest.java`: Test valid creation, null rejection, non-positive rejection
- `TaskStateTest.java`: Test all enum values exist
- `TaskCategoryTest.java`: Test all enum values exist

#### Definition of Done
- [ ] All 4 ID value objects created with validation
- [ ] Both enums created
- [ ] Unit tests pass for all value objects
- [ ] No framework imports (pure Java only)

---

### TASK F-3: Domain Entities
**Assignee**: Anna  
**Depends On**: F-2  
**Estimated Time**: 3-4 hours

#### Objective
Create domain entity classes. These are POJOs with NO JPA annotations.

#### Files to Create

**`model/User.java`**
```java
package de.thws.kancli.application.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class User {
    private final UserId id;
    private String username;
    private String email;
    private String passwordHash;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Private constructor - use factory methods
    private User(UserId id, String username, String email, String passwordHash,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.username = validateUsername(username);
        this.email = validateEmail(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    // Factory method for new users (no ID yet)
    public static User createNew(String username, String email, String passwordHash) {
        LocalDateTime now = LocalDateTime.now();
        return new User(null, username, email, passwordHash, now, now);
    }

    // Factory method for reconstitution from persistence
    public static User reconstitute(UserId id, String username, String email,
                                    String passwordHash, LocalDateTime createdAt,
                                    LocalDateTime updatedAt) {
        return new User(id, username, email, passwordHash, createdAt, updatedAt);
    }

    // Validation methods
    private static String validateUsername(String username) {
        if (username == null || username.length() < 3 || username.length() > 50) {
            throw new IllegalArgumentException("Username must be 3-50 characters");
        }
        return username;
    }

    private static String validateEmail(String email) {
        if (email == null || !email.matches("^[^@]+@[^@]+\\.[^@]+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return email;
    }

    // Business methods
    public void updateUsername(String newUsername) {
        this.username = validateUsername(newUsername);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateEmail(String newEmail) {
        this.email = validateEmail(newEmail);
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePassword(String newPasswordHash) {
        this.passwordHash = Objects.requireNonNull(newPasswordHash);
        this.updatedAt = LocalDateTime.now();
    }

    // Getters (no setters - immutable-ish)
    public UserId getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public boolean hasId() { return id != null; }
}
```

**`model/Project.java`**
```java
package de.thws.kancli.application.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Project {
    private final ProjectId id;
    private String name;
    private String description;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Project(ProjectId id, String name, String description,
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = validateName(name);
        this.description = description; // nullable
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Project createNew(String name, String description) {
        LocalDateTime now = LocalDateTime.now();
        return new Project(null, name, description, now, now);
    }

    public static Project reconstitute(ProjectId id, String name, String description,
                                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Project(id, name, description, createdAt, updatedAt);
    }

    private static String validateName(String name) {
        if (name == null || name.length() < 1 || name.length() > 100) {
            throw new IllegalArgumentException("Project name must be 1-100 characters");
        }
        return name;
    }

    public void updateName(String newName) {
        this.name = validateName(newName);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public ProjectId getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public boolean hasId() { return id != null; }
}
```

**`model/Task.java`**
```java
package de.thws.kancli.application.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Task {
    private final TaskId id;
    private String title;
    private String description;
    private TaskState state;
    private TaskCategory category;
    private final ProjectId projectId;
    private UserId assignedUserId; // nullable
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Task(TaskId id, String title, String description, TaskState state,
                 TaskCategory category, ProjectId projectId, UserId assignedUserId,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = validateTitle(title);
        this.description = description;
        this.state = Objects.requireNonNull(state);
        this.category = Objects.requireNonNull(category);
        this.projectId = Objects.requireNonNull(projectId);
        this.assignedUserId = assignedUserId; // nullable
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Task createNew(String title, String description, TaskCategory category,
                                 ProjectId projectId, UserId assignedUserId) {
        LocalDateTime now = LocalDateTime.now();
        return new Task(null, title, description, TaskState.TODO, category,
                       projectId, assignedUserId, now, now);
    }

    public static Task reconstitute(TaskId id, String title, String description,
                                    TaskState state, TaskCategory category,
                                    ProjectId projectId, UserId assignedUserId,
                                    LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Task(id, title, description, state, category, projectId,
                       assignedUserId, createdAt, updatedAt);
    }

    private static String validateTitle(String title) {
        if (title == null || title.length() < 3 || title.length() > 200) {
            throw new IllegalArgumentException("Task title must be 3-200 characters");
        }
        return title;
    }

    // Business methods
    public void moveTo(TaskState newState) {
        this.state = Objects.requireNonNull(newState);
        this.updatedAt = LocalDateTime.now();
    }

    public void assignTo(UserId userId) {
        this.assignedUserId = userId; // can be null to unassign
        this.updatedAt = LocalDateTime.now();
    }

    public void unassign() {
        this.assignedUserId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateTitle(String newTitle) {
        this.title = validateTitle(newTitle);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateCategory(TaskCategory newCategory) {
        this.category = Objects.requireNonNull(newCategory);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isAssigned() {
        return assignedUserId != null;
    }

    // Getters
    public TaskId getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskState getState() { return state; }
    public TaskCategory getCategory() { return category; }
    public ProjectId getProjectId() { return projectId; }
    public UserId getAssignedUserId() { return assignedUserId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public boolean hasId() { return id != null; }
}
```

**`model/Tag.java`**
```java
package de.thws.kancli.application.domain.model;

import java.util.Objects;

public class Tag {
    private final TagId id;
    private final String name;

    private Tag(TagId id, String name) {
        this.id = id;
        this.name = validateName(name);
    }

    public static Tag createNew(String name) {
        return new Tag(null, name);
    }

    public static Tag reconstitute(TagId id, String name) {
        return new Tag(id, name);
    }

    private static String validateName(String name) {
        if (name == null || name.length() < 1 || name.length() > 50) {
            throw new IllegalArgumentException("Tag name must be 1-50 characters");
        }
        return name;
    }

    public TagId getId() { return id; }
    public String getName() { return name; }
    
    public boolean hasId() { return id != null; }
}
```

**`model/ProjectUser.java`** (Join entity)
```java
package de.thws.kancli.application.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class ProjectUser {
    private final ProjectId projectId;
    private final UserId userId;
    private final LocalDateTime assignedAt;

    private ProjectUser(ProjectId projectId, UserId userId, LocalDateTime assignedAt) {
        this.projectId = Objects.requireNonNull(projectId);
        this.userId = Objects.requireNonNull(userId);
        this.assignedAt = Objects.requireNonNull(assignedAt);
    }

    public static ProjectUser create(ProjectId projectId, UserId userId) {
        return new ProjectUser(projectId, userId, LocalDateTime.now());
    }

    public static ProjectUser reconstitute(ProjectId projectId, UserId userId,
                                           LocalDateTime assignedAt) {
        return new ProjectUser(projectId, userId, assignedAt);
    }

    public ProjectId getProjectId() { return projectId; }
    public UserId getUserId() { return userId; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
```

**`model/TaskTag.java`** (Join entity)
```java
package de.thws.kancli.application.domain.model;

import java.util.Objects;

public class TaskTag {
    private final TaskId taskId;
    private final TagId tagId;

    private TaskTag(TaskId taskId, TagId tagId) {
        this.taskId = Objects.requireNonNull(taskId);
        this.tagId = Objects.requireNonNull(tagId);
    }

    public static TaskTag create(TaskId taskId, TagId tagId) {
        return new TaskTag(taskId, tagId);
    }

    public TaskId getTaskId() { return taskId; }
    public TagId getTagId() { return tagId; }
}
```

#### Unit Tests Required
- `UserTest.java`: Test factory methods, validation, business methods
- `ProjectTest.java`: Test factory methods, validation, update methods
- `TaskTest.java`: Test state transitions, assignment, validation
- `TagTest.java`: Test factory methods, validation

#### Definition of Done
- [ ] All 6 domain entities created
- [ ] All validation rules implemented
- [ ] Factory methods for creation and reconstitution
- [ ] Business methods where appropriate
- [ ] Unit tests pass
- [ ] No framework imports

---

### TASK F-4: Outbound Port Interfaces (Repositories)
**Assignee**: Daniel  
**Depends On**: F-3  
**Estimated Time**: 3-4 hours

#### Objective
Define repository interfaces that the domain uses. These interfaces define the CONTRACT that the persistence layer must fulfill.

#### Supporting Types

**`port/out/Page.java`**
```java
package de.thws.kancli.application.port.out;

import java.util.List;

public record Page<T>(
    List<T> content,
    int pageNumber,
    int pageSize,
    long totalElements,
    int totalPages
) {
    public boolean hasNext() {
        return pageNumber < totalPages - 1;
    }

    public boolean hasPrevious() {
        return pageNumber > 0;
    }

    public boolean isFirst() {
        return pageNumber == 0;
    }

    public boolean isLast() {
        return pageNumber >= totalPages - 1;
    }
}
```

**`port/out/PageRequest.java`**
```java
package de.thws.kancli.application.port.out;

public record PageRequest(int page, int size) {
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageRequest {
        if (page < 0) page = 0;
        if (size < 1) size = DEFAULT_SIZE;
        if (size > MAX_SIZE) size = MAX_SIZE;
    }

    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size);
    }

    public static PageRequest firstPage() {
        return new PageRequest(0, DEFAULT_SIZE);
    }

    public int offset() {
        return page * size;
    }
}
```

#### Repository Interfaces

**`port/out/UserRepository.java`**
```java
package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.domain.model.UserId;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UserId id);
    Page<User> findAll(PageRequest pageRequest);
    Page<User> findByUsernameContaining(String username, PageRequest pageRequest);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    void deleteById(UserId id);
    boolean existsById(UserId id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    long count();
}
```

**`port/out/ProjectRepository.java`**
```java
package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.model.Project;
import de.thws.kancli.application.domain.model.ProjectId;

import java.util.Optional;

public interface ProjectRepository {
    Project save(Project project);
    Optional<Project> findById(ProjectId id);
    Page<Project> findAll(PageRequest pageRequest);
    Page<Project> findByNameContaining(String name, PageRequest pageRequest);
    Optional<Project> findByName(String name);
    void deleteById(ProjectId id);
    boolean existsById(ProjectId id);
    boolean existsByName(String name);
    long count();
}
```

**`port/out/TaskRepository.java`**
```java
package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.model.*;

import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(TaskId id);
    Page<Task> findAll(PageRequest pageRequest);
    Page<Task> findByProjectId(ProjectId projectId, PageRequest pageRequest);
    Page<Task> findByAssignedUserId(UserId userId, PageRequest pageRequest);
    Page<Task> findByState(TaskState state, PageRequest pageRequest);
    Page<Task> findByCategory(TaskCategory category, PageRequest pageRequest);
    Page<Task> findByProjectIdAndState(ProjectId projectId, TaskState state, PageRequest pageRequest);
    void deleteById(TaskId id);
    void deleteByProjectId(ProjectId projectId);
    boolean existsById(TaskId id);
    long count();
    long countByProjectId(ProjectId projectId);
}
```

**`port/out/TagRepository.java`**
```java
package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.model.Tag;
import de.thws.kancli.application.domain.model.TagId;

import java.util.Optional;

public interface TagRepository {
    Tag save(Tag tag);
    Optional<Tag> findById(TagId id);
    Optional<Tag> findByName(String name);
    Page<Tag> findAll(PageRequest pageRequest);
    Page<Tag> findByNameContaining(String name, PageRequest pageRequest);
    void deleteById(TagId id);
    boolean existsById(TagId id);
    boolean existsByName(String name);
    long count();
}
```

**`port/out/ProjectUserRepository.java`**
```java
package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.domain.model.ProjectUser;
import de.thws.kancli.application.domain.model.UserId;

import java.util.List;

public interface ProjectUserRepository {
    ProjectUser save(ProjectUser projectUser);
    List<ProjectUser> findByProjectId(ProjectId projectId);
    List<ProjectUser> findByUserId(UserId userId);
    void delete(ProjectId projectId, UserId userId);
    void deleteByProjectId(ProjectId projectId);
    void deleteByUserId(UserId userId);
    boolean exists(ProjectId projectId, UserId userId);
}
```

**`port/out/TaskTagRepository.java`**
```java
package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.model.TagId;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.domain.model.TaskTag;

import java.util.List;

public interface TaskTagRepository {
    TaskTag save(TaskTag taskTag);
    List<TaskTag> findByTaskId(TaskId taskId);
    List<TaskTag> findByTagId(TagId tagId);
    void delete(TaskId taskId, TagId tagId);
    void deleteByTaskId(TaskId taskId);
    void deleteByTagId(TagId tagId);
    boolean exists(TaskId taskId, TagId tagId);
}
```

#### Definition of Done
- [ ] All 6 repository interfaces created
- [ ] Page and PageRequest records created
- [ ] All method signatures include appropriate return types
- [ ] No implementation code (interfaces only)
- [ ] Javadoc for non-obvious methods

---

### TASK F-5: Inbound Port Interfaces (Use Cases)
**Assignee**: Anna  
**Depends On**: F-3  
**Estimated Time**: 4-5 hours

#### Objective
Define use case interfaces (inbound ports). These define WHAT the application can do, not HOW.

#### Pattern: Command/Query + Result

Each use case follows this pattern:
1. A Command/Query record for input
2. A Result class for output (success or failure)
3. A single-method interface

#### Result Pattern Base

**`port/in/Result.java`**
```java
package de.thws.kancli.application.port.in;

import java.util.Optional;
import java.util.function.Function;

public sealed interface Result<T> {
    
    record Success<T>(T value) implements Result<T> {}
    record Failure<T>(String errorCode, String message) implements Result<T> {}

    default boolean isSuccess() {
        return this instanceof Success;
    }

    default boolean isFailure() {
        return this instanceof Failure;
    }

    default Optional<T> getValue() {
        return this instanceof Success<T> s ? Optional.of(s.value()) : Optional.empty();
    }

    default Optional<String> getError() {
        return this instanceof Failure<T> f ? Optional.of(f.message()) : Optional.empty();
    }

    default Optional<String> getErrorCode() {
        return this instanceof Failure<T> f ? Optional.of(f.errorCode()) : Optional.empty();
    }

    default <U> Result<U> map(Function<T, U> mapper) {
        return switch (this) {
            case Success<T> s -> new Success<>(mapper.apply(s.value()));
            case Failure<T> f -> new Failure<>(f.errorCode(), f.message());
        };
    }

    // Common error codes
    String NOT_FOUND = "NOT_FOUND";
    String ALREADY_EXISTS = "ALREADY_EXISTS";
    String VALIDATION_ERROR = "VALIDATION_ERROR";
    String CONFLICT = "CONFLICT";
}
```

#### User Use Cases

**`port/in/user/CreateUserUseCase.java`**
```java
package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.port.in.Result;

public interface CreateUserUseCase {
    
    record CreateUserCommand(
        String username,
        String email,
        String password
    ) {}

    Result<User> execute(CreateUserCommand command);
}
```

**`port/in/user/GetUserUseCase.java`**
```java
package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

public interface GetUserUseCase {
    Result<User> execute(UserId id);
}
```

**`port/in/user/GetAllUsersUseCase.java`**
```java
package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllUsersUseCase {
    
    record GetAllUsersQuery(
        String usernameFilter,  // nullable
        PageRequest pageRequest
    ) {}

    Page<User> execute(GetAllUsersQuery query);
}
```

**`port/in/user/UpdateUserUseCase.java`**
```java
package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

public interface UpdateUserUseCase {
    
    record UpdateUserCommand(
        UserId userId,
        String username,    // nullable = no change
        String email,       // nullable = no change
        String password     // nullable = no change
    ) {}

    Result<User> execute(UpdateUserCommand command);
}
```

**`port/in/user/DeleteUserUseCase.java`**
```java
package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteUserUseCase {
    Result<Void> execute(UserId id);
}
```

#### Project Use Cases

**`port/in/project/CreateProjectUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.Project;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

import java.util.List;

public interface CreateProjectUseCase {
    
    record CreateProjectCommand(
        String name,
        String description,
        List<UserId> initialUserIds  // can be empty
    ) {}

    Result<Project> execute(CreateProjectCommand command);
}
```

**`port/in/project/GetProjectUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.Project;
import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.port.in.Result;

public interface GetProjectUseCase {
    Result<Project> execute(ProjectId id);
}
```

**`port/in/project/GetAllProjectsUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.Project;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllProjectsUseCase {
    
    record GetAllProjectsQuery(
        String nameFilter,
        PageRequest pageRequest
    ) {}

    Page<Project> execute(GetAllProjectsQuery query);
}
```

**`port/in/project/UpdateProjectUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.Project;
import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.port.in.Result;

public interface UpdateProjectUseCase {
    
    record UpdateProjectCommand(
        ProjectId projectId,
        String name,
        String description
    ) {}

    Result<Project> execute(UpdateProjectCommand command);
}
```

**`port/in/project/DeleteProjectUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteProjectUseCase {
    Result<Void> execute(ProjectId id);
}
```

**`port/in/project/AssignUserToProjectUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.domain.model.ProjectUser;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

public interface AssignUserToProjectUseCase {
    
    record AssignUserCommand(
        ProjectId projectId,
        UserId userId
    ) {}

    Result<ProjectUser> execute(AssignUserCommand command);
}
```

**`port/in/project/RemoveUserFromProjectUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

public interface RemoveUserFromProjectUseCase {
    Result<Void> execute(ProjectId projectId, UserId userId);
}
```

**`port/in/project/GetProjectUsersUseCase.java`**
```java
package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.model.ProjectId;
import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.port.in.Result;

import java.util.List;

public interface GetProjectUsersUseCase {
    Result<List<User>> execute(ProjectId projectId);
}
```

#### Task Use Cases

**`port/in/task/CreateTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.*;
import de.thws.kancli.application.port.in.Result;

public interface CreateTaskUseCase {
    
    record CreateTaskCommand(
        String title,
        String description,
        TaskCategory category,
        ProjectId projectId,
        UserId assignedUserId  // nullable
    ) {}

    Result<Task> execute(CreateTaskCommand command);
}
```

**`port/in/task/GetTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface GetTaskUseCase {
    Result<Task> execute(TaskId id);
}
```

**`port/in/task/GetAllTasksUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.*;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllTasksUseCase {
    
    record GetTasksQuery(
        ProjectId projectId,    // nullable
        UserId assignedUserId,  // nullable
        TaskState state,        // nullable
        TaskCategory category,  // nullable
        PageRequest pageRequest
    ) {}

    Page<Task> execute(GetTasksQuery query);
}
```

**`port/in/task/UpdateTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskCategory;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface UpdateTaskUseCase {
    
    record UpdateTaskCommand(
        TaskId taskId,
        String title,           // nullable = no change
        String description,     // nullable = no change
        TaskCategory category   // nullable = no change
    ) {}

    Result<Task> execute(UpdateTaskCommand command);
}
```

**`port/in/task/DeleteTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteTaskUseCase {
    Result<Void> execute(TaskId id);
}
```

**`port/in/task/AssignTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;

public interface AssignTaskUseCase {
    
    record AssignTaskCommand(
        TaskId taskId,
        UserId userId
    ) {}

    Result<Task> execute(AssignTaskCommand command);
}
```

**`port/in/task/UnassignTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface UnassignTaskUseCase {
    Result<Task> execute(TaskId id);
}
```

**`port/in/task/MoveTaskStateUseCase.java`**
```java
package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.domain.model.TaskState;
import de.thws.kancli.application.port.in.Result;

public interface MoveTaskStateUseCase {
    
    record MoveTaskStateCommand(
        TaskId taskId,
        TaskState newState
    ) {}

    Result<Task> execute(MoveTaskStateCommand command);
}
```

#### Tag Use Cases

**`port/in/tag/CreateTagUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.Tag;
import de.thws.kancli.application.port.in.Result;

public interface CreateTagUseCase {
    Result<Tag> execute(String name);
}
```

**`port/in/tag/GetTagUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.Tag;
import de.thws.kancli.application.domain.model.TagId;
import de.thws.kancli.application.port.in.Result;

public interface GetTagUseCase {
    Result<Tag> execute(TagId id);
}
```

**`port/in/tag/GetAllTagsUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.Tag;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllTagsUseCase {
    
    record GetAllTagsQuery(
        String nameFilter,
        PageRequest pageRequest
    ) {}

    Page<Tag> execute(GetAllTagsQuery query);
}
```

**`port/in/tag/DeleteTagUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.TagId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteTagUseCase {
    Result<Void> execute(TagId id);
}
```

**`port/in/tag/AddTagToTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.TagId;
import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface AddTagToTaskUseCase {
    
    record AddTagCommand(
        TaskId taskId,
        TagId tagId
    ) {}

    Result<Task> execute(AddTagCommand command);
}
```

**`port/in/tag/RemoveTagFromTaskUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.TagId;
import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface RemoveTagFromTaskUseCase {
    Result<Task> execute(TaskId taskId, TagId tagId);
}
```

**`port/in/tag/GetTaskTagsUseCase.java`**
```java
package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.model.Tag;
import de.thws.kancli.application.domain.model.TaskId;
import de.thws.kancli.application.port.in.Result;

import java.util.List;

public interface GetTaskTagsUseCase {
    Result<List<Tag>> execute(TaskId taskId);
}
```

#### Definition of Done
- [ ] All use case interfaces created
- [ ] Result pattern implemented
- [ ] Command/Query records for all use cases
- [ ] No implementation code
- [ ] All imports correct

---

## PHASE 1: PARALLEL DEVELOPMENT

> **Timeline**: Dec 24 - Jan 5  
> **Goal**: Implement all three layers independently

---

## STREAM A: Domain Services (Anna)

### TASK A-1: Password Service
**Depends On**: F-1 (scaffolding with Argon2 dependency)  
**Estimated Time**: 1-2 hours

#### Objective
Create a password hashing service using Argon2.

**`service/PasswordService.java`**
```java
package de.thws.kancli.application.domain.service;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PasswordService {
    
    private final Argon2 argon2 = Argon2Factory.create(
        Argon2Factory.Argon2Types.ARGON2id
    );

    public String hash(String password) {
        return argon2.hash(10, 65536, 1, password.toCharArray());
    }

    public boolean verify(String hash, String password) {
        return argon2.verify(hash, password.toCharArray());
    }
}
```

#### Unit Test
```java
@Test
void hashAndVerify() {
    PasswordService service = new PasswordService();
    String hash = service.hash("secret123");
    assertTrue(service.verify(hash, "secret123"));
    assertFalse(service.verify(hash, "wrongpassword"));
}
```

#### Definition of Done
- [ ] PasswordService implemented
- [ ] Unit test passes
- [ ] Hash format is Argon2id

---

### TASK A-2: User Service Implementation
**Depends On**: F-4, F-5, A-1  
**Estimated Time**: 4-5 hours

#### Objective
Implement all user-related use cases.

**`service/UserService.java`**
```java
package de.thws.kancli.application.domain.service;

import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.user.*;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UserService implements 
        CreateUserUseCase,
        GetUserUseCase,
        GetAllUsersUseCase,
        UpdateUserUseCase,
        DeleteUserUseCase {

    @Inject
    UserRepository userRepository;

    @Inject
    PasswordService passwordService;

    @Override
    @Transactional
    public Result<User> execute(CreateUserCommand command) {
        // Check username uniqueness
        if (userRepository.existsByUsername(command.username())) {
            return new Result.Failure<>(Result.ALREADY_EXISTS, 
                "Username already exists: " + command.username());
        }
        
        // Check email uniqueness
        if (userRepository.existsByEmail(command.email())) {
            return new Result.Failure<>(Result.ALREADY_EXISTS,
                "Email already exists: " + command.email());
        }

        try {
            String passwordHash = passwordService.hash(command.password());
            User user = User.createNew(command.username(), command.email(), passwordHash);
            User saved = userRepository.save(user);
            return new Result.Success<>(saved);
        } catch (IllegalArgumentException e) {
            return new Result.Failure<>(Result.VALIDATION_ERROR, e.getMessage());
        }
    }

    @Override
    public Result<User> execute(UserId id) {
        return userRepository.findById(id)
            .<Result<User>>map(Result.Success::new)
            .orElse(new Result.Failure<>(Result.NOT_FOUND, "User not found: " + id.value()));
    }

    @Override
    public Page<User> execute(GetAllUsersQuery query) {
        if (query.usernameFilter() != null && !query.usernameFilter().isBlank()) {
            return userRepository.findByUsernameContaining(
                query.usernameFilter(), query.pageRequest());
        }
        return userRepository.findAll(query.pageRequest());
    }

    @Override
    @Transactional
    public Result<User> execute(UpdateUserCommand command) {
        return userRepository.findById(command.userId())
            .map(user -> {
                try {
                    if (command.username() != null) {
                        // Check uniqueness if changing username
                        if (!user.getUsername().equals(command.username()) 
                            && userRepository.existsByUsername(command.username())) {
                            return new Result.Failure<User>(Result.ALREADY_EXISTS,
                                "Username already exists: " + command.username());
                        }
                        user.updateUsername(command.username());
                    }
                    if (command.email() != null) {
                        // Check uniqueness if changing email
                        if (!user.getEmail().equals(command.email())
                            && userRepository.existsByEmail(command.email())) {
                            return new Result.Failure<User>(Result.ALREADY_EXISTS,
                                "Email already exists: " + command.email());
                        }
                        user.updateEmail(command.email());
                    }
                    if (command.password() != null) {
                        user.updatePassword(passwordService.hash(command.password()));
                    }
                    User updated = userRepository.save(user);
                    return new Result.Success<>(updated);
                } catch (IllegalArgumentException e) {
                    return new Result.Failure<User>(Result.VALIDATION_ERROR, e.getMessage());
                }
            })
            .orElse(new Result.Failure<>(Result.NOT_FOUND, 
                "User not found: " + command.userId().value()));
    }

    @Override
    @Transactional
    public Result<Void> execute(UserId id) {
        if (!userRepository.existsById(id)) {
            return new Result.Failure<>(Result.NOT_FOUND, "User not found: " + id.value());
        }
        userRepository.deleteById(id);
        return new Result.Success<>(null);
    }
}
```

#### Unit Tests Required (with mocked repository)
- Create user: success, duplicate username, duplicate email, invalid data
- Get user: found, not found
- Get all users: with filter, without filter, pagination
- Update user: success, not found, duplicate username/email
- Delete user: success, not found

#### Definition of Done
- [ ] All use case interfaces implemented
- [ ] Validation enforced
- [ ] Uniqueness constraints checked
- [ ] Password hashing used
- [ ] Unit tests with mocks pass

---

### TASK A-3: Project Service Implementation
**Depends On**: F-4, F-5  
**Estimated Time**: 5-6 hours

#### Objective
Implement all project-related use cases, including user assignment.

**Key Business Rules**:
1. Project name must be unique
2. When creating a project with users, all user IDs must exist
3. Cannot assign same user twice
4. Deleting a project cascades to project_user entries and associated tasks

**`service/ProjectService.java`** - Implementation pattern similar to UserService

#### Unit Tests Required
- Create project: with users, without users, invalid user ID, duplicate name
- Assign user: success, project not found, user not found, already assigned
- Remove user: success, not found
- Get project users
- Delete project (cascade)

#### Definition of Done
- [ ] All use case interfaces implemented
- [ ] User assignment validation works
- [ ] Cascade deletion handled
- [ ] Unit tests pass

---

### TASK A-4: Task Service Implementation
**Depends On**: F-4, F-5  
**Estimated Time**: 5-6 hours

#### Objective
Implement all task-related use cases.

**Key Business Rules**:
1. Task must belong to existing project
2. If assignee specified, user must exist
3. All state transitions allowed (TODO ↔ IN_PROGRESS ↔ DONE)
4. `updatedAt` must be updated on any modification

**`service/TaskService.java`** - Implementation pattern similar to UserService

#### Unit Tests Required
- Create task: with assignee, without assignee, invalid project, invalid assignee
- Move state: all transitions
- Assign/unassign
- Delete task

#### Definition of Done
- [ ] All use case interfaces implemented
- [ ] State transitions work
- [ ] Assignment works
- [ ] updatedAt updated correctly
- [ ] Unit tests pass

---

### TASK A-5: Tag Service Implementation
**Depends On**: F-4, F-5  
**Estimated Time**: 3-4 hours

#### Objective
Implement all tag-related use cases.

**Key Business Rules**:
1. Tag names must be unique
2. Cannot add duplicate tag to task
3. Adding/removing tags updates task's `updatedAt`

**`service/TagService.java`** - Implementation pattern similar to UserService

#### Unit Tests Required
- Create tag: success, duplicate name
- Add to task: success, already exists, task not found, tag not found
- Remove from task
- Get task tags

#### Definition of Done
- [ ] All use case interfaces implemented
- [ ] Task updatedAt updated when tags change
- [ ] Unit tests pass

---

## STREAM B: Persistence Layer (Daniel)

### TASK B-1: JPA Entities
**Depends On**: F-3  
**Estimated Time**: 4-5 hours

#### Objective
Create JPA entities that map to MySQL database tables.

**Important**: JPA entities are SEPARATE from domain entities. They exist only in the persistence layer.

**`entities/UserEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Required by JPA
    protected UserEntity() {}

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

**`entities/ProjectEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "projects")
public class ProjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected ProjectEntity() {}

    // Getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

**`entities/TaskEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
public class TaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStateEnum state;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskCategoryEnum category;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "assigned_user_id")
    private Long assignedUserId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected TaskEntity() {}

    // Getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public TaskStateEnum getState() { return state; }
    public void setState(TaskStateEnum state) { this.state = state; }
    
    public TaskCategoryEnum getCategory() { return category; }
    public void setCategory(TaskCategoryEnum category) { this.category = category; }
    
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    
    public Long getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

**`entities/TaskStateEnum.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

public enum TaskStateEnum {
    TODO,
    IN_PROGRESS,
    DONE
}
```

**`entities/TaskCategoryEnum.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

public enum TaskCategoryEnum {
    BUG,
    FEATURE,
    IMPROVEMENT,
    RESEARCH
}
```

**`entities/TagEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "tags")
public class TagEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    protected TagEntity() {}

    // Getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
```

**`entities/ProjectUserEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "project_users")
@IdClass(ProjectUserEntity.ProjectUserId.class)
public class ProjectUserEntity {

    @Id
    @Column(name = "project_id")
    private Long projectId;

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    protected ProjectUserEntity() {}

    // Composite key class
    public static class ProjectUserId implements Serializable {
        private Long projectId;
        private Long userId;
        
        public ProjectUserId() {}
        
        public ProjectUserId(Long projectId, Long userId) {
            this.projectId = projectId;
            this.userId = userId;
        }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ProjectUserId that = (ProjectUserId) o;
            return Objects.equals(projectId, that.projectId) && 
                   Objects.equals(userId, that.userId);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(projectId, userId);
        }
    }

    // Getters and setters...
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }
}
```

**`entities/TaskTagEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "task_tags")
@IdClass(TaskTagEntity.TaskTagId.class)
public class TaskTagEntity {

    @Id
    @Column(name = "task_id")
    private Long taskId;

    @Id
    @Column(name = "tag_id")
    private Long tagId;

    protected TaskTagEntity() {}

    // Composite key class
    public static class TaskTagId implements Serializable {
        private Long taskId;
        private Long tagId;
        
        public TaskTagId() {}
        
        public TaskTagId(Long taskId, Long tagId) {
            this.taskId = taskId;
            this.tagId = tagId;
        }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TaskTagId that = (TaskTagId) o;
            return Objects.equals(taskId, that.taskId) && 
                   Objects.equals(tagId, that.tagId);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(taskId, tagId);
        }
    }

    // Getters and setters...
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    
    public Long getTagId() { return tagId; }
    public void setTagId(Long tagId) { this.tagId = tagId; }
}
```

#### Definition of Done
- [ ] All 6 JPA entities + 2 enums created
- [ ] Correct annotations (@Entity, @Table, @Id, @Column)
- [ ] Composite keys work for join tables
- [ ] Enums mapped correctly
- [ ] `mvn compile` succeeds

---

### TASK B-2: Entity Mappers
**Depends On**: B-1, F-3  
**Estimated Time**: 3-4 hours

#### Objective
Create bidirectional mappers between domain models and JPA entities.

**`mappers/UserMapper.java`**
```java
package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.UserEntity;
import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.domain.model.UserId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserMapper {

    public User toDomain(UserEntity entity) {
        if (entity == null) return null;
        
        return User.reconstitute(
            UserId.of(entity.getId()),
            entity.getUsername(),
            entity.getEmail(),
            entity.getPasswordHash(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public UserEntity toEntity(User domain) {
        if (domain == null) return null;
        
        UserEntity entity = new UserEntity();
        if (domain.hasId()) {
            entity.setId(domain.getId().value());
        }
        entity.setUsername(domain.getUsername());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
```

**`mappers/TaskMapper.java`** (includes enum conversion)
```java
package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.TaskCategoryEnum;
import de.thws.kancli.adapters.out.persistence.entities.TaskEntity;
import de.thws.kancli.adapters.out.persistence.entities.TaskStateEnum;
import de.thws.kancli.application.domain.model.*;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskMapper {

    public Task toDomain(TaskEntity entity) {
        if (entity == null) return null;
        
        return Task.reconstitute(
            TaskId.of(entity.getId()),
            entity.getTitle(),
            entity.getDescription(),
            toTaskState(entity.getState()),
            toTaskCategory(entity.getCategory()),
            ProjectId.of(entity.getProjectId()),
            entity.getAssignedUserId() != null ? UserId.of(entity.getAssignedUserId()) : null,
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    public TaskEntity toEntity(Task domain) {
        if (domain == null) return null;
        
        TaskEntity entity = new TaskEntity();
        if (domain.hasId()) {
            entity.setId(domain.getId().value());
        }
        entity.setTitle(domain.getTitle());
        entity.setDescription(domain.getDescription());
        entity.setState(toTaskStateEnum(domain.getState()));
        entity.setCategory(toTaskCategoryEnum(domain.getCategory()));
        entity.setProjectId(domain.getProjectId().value());
        entity.setAssignedUserId(domain.getAssignedUserId() != null ? 
            domain.getAssignedUserId().value() : null);
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
    
    private TaskState toTaskState(TaskStateEnum e) {
        return TaskState.valueOf(e.name());
    }
    
    private TaskStateEnum toTaskStateEnum(TaskState s) {
        return TaskStateEnum.valueOf(s.name());
    }
    
    private TaskCategory toTaskCategory(TaskCategoryEnum e) {
        return TaskCategory.valueOf(e.name());
    }
    
    private TaskCategoryEnum toTaskCategoryEnum(TaskCategory c) {
        return TaskCategoryEnum.valueOf(c.name());
    }
}
```

Create similar mappers for:
- `ProjectMapper.java`
- `TagMapper.java`
- `ProjectUserMapper.java`
- `TaskTagMapper.java`

#### Unit Tests Required
- Round-trip test: domain → entity → domain should equal original
- Null handling
- Enum conversion

#### Definition of Done
- [ ] All 6 mappers created
- [ ] Bidirectional mapping works
- [ ] Unit tests pass
- [ ] No domain model dependencies leak into entities

---

### TASK B-3: Panache Repository Implementations
**Depends On**: B-2, F-4  
**Estimated Time**: 6-8 hours

#### Objective
Implement all repository interfaces using Panache.

**`repositories/UserRepositoryImpl.java`**
```java
package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.adapters.out.persistence.entities.UserEntity;
import de.thws.kancli.adapters.out.persistence.mappers.UserMapper;
import de.thws.kancli.application.domain.model.User;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;
import de.thws.kancli.application.port.out.UserRepository;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserRepositoryImpl implements UserRepository, PanacheRepositoryBase<UserEntity, Long> {

    @Inject
    UserMapper mapper;

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        if (user.hasId()) {
            entity = getEntityManager().merge(entity);
        } else {
            persist(entity);
        }
        getEntityManager().flush();
        return mapper.toDomain(entity);
    }

    @Override
    public Optional<User> findById(UserId id) {
        return find("id", id.value())
            .firstResultOptional()
            .map(mapper::toDomain);
    }

    @Override
    public Page<User> findAll(PageRequest pageRequest) {
        long total = count();
        List<User> content = findAll()
            .page(pageRequest.page(), pageRequest.size())
            .list()
            .stream()
            .map(mapper::toDomain)
            .toList();
        
        return new Page<>(
            content,
            pageRequest.page(),
            pageRequest.size(),
            total,
            (int) Math.ceil((double) total / pageRequest.size())
        );
    }

    @Override
    public Page<User> findByUsernameContaining(String username, PageRequest pageRequest) {
        long total = count("username like ?1", "%" + username + "%");
        List<User> content = find("username like ?1", "%" + username + "%")
            .page(pageRequest.page(), pageRequest.size())
            .list()
            .stream()
            .map(mapper::toDomain)
            .toList();
        
        return new Page<>(
            content,
            pageRequest.page(),
            pageRequest.size(),
            total,
            (int) Math.ceil((double) total / pageRequest.size())
        );
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return find("username", username)
            .firstResultOptional()
            .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return find("email", email)
            .firstResultOptional()
            .map(mapper::toDomain);
    }

    @Override
    public void deleteById(UserId id) {
        delete("id", id.value());
    }

    @Override
    public boolean existsById(UserId id) {
        return count("id", id.value()) > 0;
    }

    @Override
    public boolean existsByUsername(String username) {
        return count("username", username) > 0;
    }

    @Override
    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }
}
```

Create similar implementations for:
- `ProjectRepositoryImpl.java`
- `TaskRepositoryImpl.java` (with filter combinations)
- `TagRepositoryImpl.java`
- `ProjectUserRepositoryImpl.java`
- `TaskTagRepositoryImpl.java`

#### Integration Tests Required (@QuarkusTest with Testcontainers)
```java
package de.thws.kancli.integration.persistence;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Testcontainers;

@QuarkusTest
@Testcontainers
class UserRepositoryImplIT {
    
    @Inject
    UserRepository userRepository;
    
    @Test
    void saveAndFind() {
        User user = User.createNew("testuser", "test@example.com", "hashedpw");
        User saved = userRepository.save(user);
        
        assertNotNull(saved.getId());
        
        Optional<User> found = userRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("testuser", found.get().getUsername());
    }
    
    // More tests...
}
```

#### Definition of Done
- [ ] All 6 repository implementations complete
- [ ] All interface methods implemented
- [ ] Pagination calculates correctly
- [ ] Integration tests pass with Testcontainers MySQL

---

### TASK B-4: Database Seeding
**Depends On**: B-1  
**Estimated Time**: 1-2 hours

#### Objective
Create import.sql to seed initial data for MySQL.

**`resources/import.sql`**
```sql
-- Pre-seeded tags (priority) - Required per Portfolio 01
INSERT INTO tags (id, name) VALUES (1, 'high');
INSERT INTO tags (id, name) VALUES (2, 'medium');
INSERT INTO tags (id, name) VALUES (3, 'low');

-- Optional: Sample test data for development
-- INSERT INTO users (username, email, password_hash, created_at, updated_at) 
-- VALUES ('alice', 'alice@uni.edu', '$argon2id$v=19$m=65536,t=10,p=1$...', NOW(), NOW());
```

#### Definition of Done
- [ ] import.sql created
- [ ] Priority tags (high, medium, low) inserted
- [ ] Application starts without SQL errors

---

## STREAM C: API Layer (Emma)

### TASK C-1: HATEOAS Foundation
**Depends On**: F-1  
**Estimated Time**: 3-4 hours

#### Objective
Create the hypermedia infrastructure for true REST/HATEOAS compliance.

**Important HATEOAS Principle**: The client only knows the entry point URL (`/api`). All subsequent actions are discovered through links in responses.

**`dto/Link.java`**
```java
package de.thws.kancli.adapters.in.api.dto;

public record Link(
    String rel,
    String href,
    String method,
    String title
) {
    public Link(String rel, String href, String method) {
        this(rel, href, method, null);
    }
}
```

**`dto/HypermediaResponse.java`**
```java
package de.thws.kancli.adapters.in.api.dto;

import java.util.ArrayList;
import java.util.List;

public class HypermediaResponse<T> {
    private T data;
    private List<Link> links = new ArrayList<>();

    public HypermediaResponse() {}

    public HypermediaResponse(T data) {
        this.data = data;
    }

    public HypermediaResponse<T> addLink(Link link) {
        this.links.add(link);
        return this;
    }

    public HypermediaResponse<T> addLink(String rel, String href, String method) {
        return addLink(new Link(rel, href, method));
    }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public List<Link> getLinks() { return links; }
    public void setLinks(List<Link> links) { this.links = links; }
}
```

**`dto/PagedResponse.java`**
```java
package de.thws.kancli.adapters.in.api.dto;

import de.thws.kancli.application.port.out.Page;

import java.util.List;

public class PagedResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private List<Link> links;

    public static <T, D> PagedResponse<D> from(Page<T> page, List<D> mappedContent, List<Link> links) {
        PagedResponse<D> response = new PagedResponse<>();
        response.setContent(mappedContent);
        response.setPage(page.pageNumber());
        response.setSize(page.pageSize());
        response.setTotalElements(page.totalElements());
        response.setTotalPages(page.totalPages());
        response.setLinks(links);
        return response;
    }

    // Getters and setters...
    public List<T> getContent() { return content; }
    public void setContent(List<T> content) { this.content = content; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
    public List<Link> getLinks() { return links; }
    public void setLinks(List<Link> links) { this.links = links; }
}
```

**`LinkBuilder.java`**
```java
package de.thws.kancli.adapters.in.api;

import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.application.port.out.Page;
import jakarta.ws.rs.core.UriInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LinkBuilder {

    private final UriInfo uriInfo;

    public LinkBuilder(UriInfo uriInfo) {
        this.uriInfo = uriInfo;
    }

    public String buildUri(String path) {
        return uriInfo.getBaseUriBuilder()
            .path(path)
            .build()
            .toString();
    }

    public String buildUri(String path, Object... params) {
        return uriInfo.getBaseUriBuilder()
            .path(path)
            .build(params)
            .toString();
    }

    public Link self(String path) {
        return new Link("self", buildUri(path), "GET");
    }

    public List<Link> paginationLinks(String basePath, Page<?> page, 
                                       Map<String, String> queryParams) {
        List<Link> links = new ArrayList<>();
        
        // Self
        links.add(new Link("self", buildPageUri(basePath, page.pageNumber(), 
            page.pageSize(), queryParams), "GET"));
        
        // First
        links.add(new Link("first", buildPageUri(basePath, 0, 
            page.pageSize(), queryParams), "GET"));
        
        // Last
        if (page.totalPages() > 0) {
            links.add(new Link("last", buildPageUri(basePath, page.totalPages() - 1, 
                page.pageSize(), queryParams), "GET"));
        }
        
        // Prev
        if (page.hasPrevious()) {
            links.add(new Link("prev", buildPageUri(basePath, page.pageNumber() - 1, 
                page.pageSize(), queryParams), "GET"));
        }
        
        // Next
        if (page.hasNext()) {
            links.add(new Link("next", buildPageUri(basePath, page.pageNumber() + 1, 
                page.pageSize(), queryParams), "GET"));
        }
        
        return links;
    }

    private String buildPageUri(String basePath, int page, int size, 
                                Map<String, String> queryParams) {
        var builder = uriInfo.getBaseUriBuilder()
            .path(basePath)
            .queryParam("page", page)
            .queryParam("size", size);
        
        queryParams.forEach(builder::queryParam);
        
        return builder.build().toString();
    }
}
```

#### Definition of Done
- [ ] Link, HypermediaResponse, PagedResponse records created
- [ ] LinkBuilder utility implemented
- [ ] Pagination links work correctly

---

### TASK C-2: API Entry Point
**Depends On**: C-1  
**Estimated Time**: 1-2 hours

#### Objective
Create the single known entry point for the API. This is the ONLY URL the client knows a priori.

**`controllers/ApiEntryPointResource.java`**
```java
package de.thws.kancli.adapters.in.api.controllers;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.HypermediaResponse;
import de.thws.kancli.adapters.in.api.dto.Link;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class ApiEntryPointResource {

    @GET
    public HypermediaResponse<Void> getEntryPoint(@Context UriInfo uriInfo) {
        LinkBuilder lb = new LinkBuilder(uriInfo);
        
        HypermediaResponse<Void> response = new HypermediaResponse<>();
        response.setLinks(List.of(
            new Link("self", lb.buildUri("/api"), "GET"),
            new Link("users", lb.buildUri("/api/users"), "GET", "List all users"),
            new Link("create-user", lb.buildUri("/api/users"), "POST", "Create a new user"),
            new Link("projects", lb.buildUri("/api/projects"), "GET", "List all projects"),
            new Link("create-project", lb.buildUri("/api/projects"), "POST", "Create a new project"),
            new Link("tasks", lb.buildUri("/api/tasks"), "GET", "List all tasks"),
            new Link("create-task", lb.buildUri("/api/tasks"), "POST", "Create a new task"),
            new Link("tags", lb.buildUri("/api/tags"), "GET", "List all tags"),
            new Link("create-tag", lb.buildUri("/api/tags"), "POST", "Create a new tag")
        ));
        
        return response;
    }
}
```

#### Integration Test
```java
@QuarkusTest
class ApiEntryPointResourceIT {
    
    @Test
    void entryPointReturnsLinks() {
        given()
            .when().get("/api")
            .then()
            .statusCode(200)
            .body("links.size()", greaterThan(0))
            .body("links.find { it.rel == 'users' }.href", containsString("/api/users"))
            .body("links.find { it.rel == 'projects' }.href", containsString("/api/projects"))
            .body("links.find { it.rel == 'tasks' }.href", containsString("/api/tasks"))
            .body("links.find { it.rel == 'tags' }.href", containsString("/api/tags"));
    }
}
```

#### Definition of Done
- [ ] Entry point returns all top-level links
- [ ] Integration test passes
- [ ] Response is valid JSON

---

### TASK C-3: Error Handling (RFC 7807)
**Depends On**: C-1  
**Estimated Time**: 2-3 hours

#### Objective
Implement consistent error responses following RFC 7807 Problem Details for HTTP APIs.

**`dto/ProblemDetail.java`**
```java
package de.thws.kancli.adapters.in.api.dto;

public record ProblemDetail(
    String type,
    String title,
    int status,
    String detail,
    String instance
) {
    public static ProblemDetail of(int status, String title, String detail, String instance) {
        String type = "about:blank"; // Default per RFC 7807
        return new ProblemDetail(type, title, status, detail, instance);
    }
}
```

**`exception/GlobalExceptionHandler.java`**
```java
package de.thws.kancli.adapters.in.api.exception;

import de.thws.kancli.adapters.in.api.dto.ProblemDetail;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Exception exception) {
        String instance = uriInfo.getRequestUri().toString();
        
        if (exception instanceof NotFoundException) {
            return buildResponse(404, "Not Found", exception.getMessage(), instance);
        }
        
        if (exception instanceof IllegalArgumentException) {
            return buildResponse(400, "Bad Request", exception.getMessage(), instance);
        }

        LOG.error("Unexpected error", exception);
        return buildResponse(500, "Internal Server Error", 
            "An unexpected error occurred", instance);
    }

    private Response buildResponse(int status, String title, String detail, String instance) {
        ProblemDetail problem = ProblemDetail.of(status, title, detail, instance);
        return Response.status(status)
            .type(MediaType.APPLICATION_JSON)
            .entity(problem)
            .build();
    }
}
```

#### Definition of Done
- [ ] ProblemDetail record created
- [ ] Exception mappers for common cases (400, 404, 409, 500)
- [ ] Consistent error format across API

---

### TASK C-4: Caching Infrastructure
**Depends On**: C-1  
**Estimated Time**: 3-4 hours

#### Objective
Implement HTTP caching with ETags and Cache-Control headers (required per Portfolio 03).

**`CacheFilter.java`**
```java
package de.thws.kancli.adapters.in.api;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.security.MessageDigest;
import java.util.Base64;

@Provider
public class CacheFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, 
                      ContainerResponseContext responseContext) {
        
        if (!"GET".equals(requestContext.getMethod()) 
            || responseContext.getStatus() != 200) {
            return;
        }

        Object entity = responseContext.getEntity();
        if (entity != null) {
            String etag = generateETag(entity);
            responseContext.getHeaders().putSingle("ETag", "\"" + etag + "\"");
            
            String ifNoneMatch = requestContext.getHeaderString("If-None-Match");
            if (ifNoneMatch != null && ifNoneMatch.equals("\"" + etag + "\"")) {
                responseContext.setStatus(304);
                responseContext.setEntity(null);
                return;
            }
            
            String path = requestContext.getUriInfo().getPath();
            if (path.contains("/users")) {
                responseContext.getHeaders().putSingle("Cache-Control", "private, max-age=60");
            } else {
                responseContext.getHeaders().putSingle("Cache-Control", "public, max-age=300");
            }
        }
    }

    private String generateETag(Object entity) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(entity.toString().getBytes());
            return Base64.getEncoder().encodeToString(digest);
        } catch (Exception e) {
            return String.valueOf(entity.hashCode());
        }
    }
}
```

#### Definition of Done
- [ ] ETag generation works
- [ ] If-None-Match returns 304
- [ ] Cache-Control headers set

---

### TASK C-5: API DTOs and C-6: DTO Mappers
**Depends On**: C-1, F-3  
**Estimated Time**: 4-5 hours combined

Create all request/response DTOs and mappers as detailed in earlier sections.

---

## PHASE 2: INTEGRATION

### TASK I-1 through I-4: API Controllers
**Estimated Time**: 15-20 hours total

Implement User, Project, Task, and Tag REST controllers with full HATEOAS support as detailed earlier.

---

### TASK I-5: End-to-End Integration Tests
**Estimated Time**: 4-6 hours

Test complete user journeys via hypermedia navigation only.

---

### TASK I-6: Docker Configuration
**Estimated Time**: 3-4 hours

**`pom-docker.xml`** additions for integration tests:
```xml
<plugin>
    <groupId>io.fabric8</groupId>
    <artifactId>docker-maven-plugin</artifactId>
    <version>0.43.4</version>
    <configuration>
        <images>
            <image>
                <name>mysql:8.0</name>
                <alias>mysql</alias>
                <run>
                    <env>
                        <MYSQL_ROOT_PASSWORD>root</MYSQL_ROOT_PASSWORD>
                        <MYSQL_DATABASE>kancli</MYSQL_DATABASE>
                        <MYSQL_USER>kancli</MYSQL_USER>
                        <MYSQL_PASSWORD>kancli</MYSQL_PASSWORD>
                    </env>
                    <ports>
                        <port>3306:3306</port>
                    </ports>
                    <wait>
                        <log>ready for connections</log>
                        <time>60000</time>
                    </wait>
                </run>
            </image>
        </images>
    </configuration>
</plugin>
```

---

## PHASE 3: FINALIZATION

### Documentation Tasks (F-DOC-1, F-DOC-2, F-DOC-3)

Complete README, LaTeX report, and screencast video as per Portfolio 03 and 04 requirements.

---

## Quick Reference

| Component | Owner | Key Tasks |
|-----------|-------|-----------|
| Domain Models | Anna | F-2, F-3, F-5 |
| Domain Services | Anna | A-1 through A-5 |
| Repository Interfaces | Daniel | F-4 |
| JPA Entities | Daniel | B-1, B-2 |
| Repository Impl | Daniel | B-3, B-4 |
| HATEOAS Infrastructure | Emma | C-1 through C-6 |
| API Controllers | Emma | I-1 through I-4 |
| Docker | Daniel | I-6 |
| Integration Tests | All | I-5 |
| Documentation | All | F-DOC-1, F-DOC-2, F-DOC-3 |

---

## Critical Reminders

### Database Configuration
- **MySQL** is used, NOT H2
- Connection: `jdbc:mysql://localhost:3306/kancli`
- Credentials: `kancli/kancli`
- Use **Testcontainers** for integration tests

### HATEOAS Requirements
- Client ONLY knows entry point `/api`
- ALL actions discovered via hypermedia links
- Every response includes `links` array

### Portfolio 03 Checklist
- [ ] Hexagonal architecture (domain isolated from infrastructure)
- [ ] REST with filtering and paging
- [ ] Caching strategy (ETag + Cache-Control)
- [ ] HATEOAS hypermedia links
- [ ] Unit tests (business logic) + Integration tests (API)
- [ ] Docker for `mvn verify`
- [ ] At least 1-to-n relationship (Project → Tasks)

### Portfolio 04 Sections
1. Project Introduction
2. Software Architecture (hexagonal explanation)
3. API Technology (REST/HATEOAS)
4. Implementation Details
5. Testing Strategy
6. Learning Outcomes