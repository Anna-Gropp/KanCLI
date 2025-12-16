# KanCLI: Parallelized Task Breakdown

## Team Assignments
- **Developer A (Anna)**: Domain + Use Cases
- **Developer B (Daniel)**: Persistence Layer
- **Developer C (Emma)**: API Layer + Infrastructure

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
│  │ Unit Tests      │  │ Unit Tests      │  │ Caching         │              │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘              │
└─────────────────────────────────────────────────────────────────────────────┘
                                        ↓
┌─────────────────────────────────────────────────────────────────────────────┐
│                    PHASE 2: INTEGRATION (ALL)                               │
│  ┌──────────────────────────────────────────────────────────────────┐       │
│  │ API Controllers + Integration Tests + Docker + Documentation     │       │
│  └──────────────────────────────────────────────────────────────────┘       │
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
**Estimated Time**: 2-3 hours

#### Objective
Set up the Maven project with correct package structure and dependencies.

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
├── unit/                        # Unit tests
│   ├── domain/
│   └── persistence/
└── integration/                 # Integration tests (*IT.java)

src/test/docker/
└── Dockerfile
```

#### Required Changes to pom.xml

```xml
<!-- REPLACE quarkus-jdbc-mysql with H2 for dev -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jdbc-h2</artifactId>
</dependency>

<!-- ADD Argon2 for password hashing -->
<dependency>
    <groupId>de.mkammerer</groupId>
    <artifactId>argon2-jvm</artifactId>
    <version>2.11</version>
</dependency>

<!-- KEEP MySQL for production profile if needed -->
```

#### application.properties
```properties
# Database - H2 for development
quarkus.datasource.db-kind=h2
quarkus.datasource.jdbc.url=jdbc:h2:mem:kancli;DB_CLOSE_DELAY=-1
quarkus.datasource.username=sa
quarkus.datasource.password=

# Hibernate
quarkus.hibernate-orm.database.generation=drop-and-create
quarkus.hibernate-orm.log.sql=true
quarkus.hibernate-orm.sql-load-script=import.sql

# Jackson
quarkus.jackson.fail-on-unknown-properties=false
```

#### Definition of Done
- [ ] `mvn compile` succeeds
- [ ] `mvn test` runs (even with 0 tests)
- [ ] Package structure created with placeholder README in each directory
- [ ] application.properties configured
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
4. Deleting a project cascades to project_user entries (handled by repository)

**`service/ProjectService.java`** - Implementation pattern similar to UserService

#### Unit Tests Required
- Create project: with users, without users, invalid user ID, duplicate name
- Assign user: success, project not found, user not found, already assigned
- Remove user: success, not found
- Get project users
- Delete project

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
Create JPA entities that map to database tables.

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

    @Column(name = "password_hash", nullable = false)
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
    @Column(nullable = false)
    private TaskStateEnum state;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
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
}

// Separate enum files for JPA
// entities/TaskStateEnum.java
enum TaskStateEnum { TODO, IN_PROGRESS, DONE }

// entities/TaskCategoryEnum.java  
enum TaskCategoryEnum { BUG, FEATURE, IMPROVEMENT, RESEARCH }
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
}
```

**`entities/ProjectUserEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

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
        
        // equals and hashCode required
    }

    // Getters and setters...
}
```

**`entities/TaskTagEntity.java`**
```java
package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.io.Serializable;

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
        
        // equals and hashCode required
    }

    // Getters and setters...
}
```

#### Definition of Done
- [ ] All 6 JPA entities created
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

Create similar mappers for:
- `ProjectMapper.java`
- `TaskMapper.java` (includes enum mapping)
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

#### Integration Tests Required (@QuarkusTest)
- CRUD operations for all repositories
- Pagination works correctly
- Filtering works correctly

#### Definition of Done
- [ ] All 6 repository implementations complete
- [ ] All interface methods implemented
- [ ] Pagination calculates correctly
- [ ] Integration tests pass with H2

---

### TASK B-4: Database Seeding
**Depends On**: B-1  
**Estimated Time**: 1-2 hours

#### Objective
Create import.sql to seed initial data.

**`resources/import.sql`**
```sql
-- Pre-seeded tags (priority)
INSERT INTO tags (id, name) VALUES (1, 'high');
INSERT INTO tags (id, name) VALUES (2, 'medium');
INSERT INTO tags (id, name) VALUES (3, 'low');

-- Optional: Test data for development
-- INSERT INTO users (username, email, password_hash, created_at, updated_at) 
-- VALUES ('testuser', 'test@example.com', '$argon2id$...', NOW(), NOW());
```

#### Definition of Done
- [ ] import.sql created
- [ ] Priority tags inserted
- [ ] Application starts without SQL errors

---

## STREAM C: API Layer (Emma)

### TASK C-1: HATEOAS Foundation
**Depends On**: F-1  
**Estimated Time**: 3-4 hours

#### Objective
Create the hypermedia infrastructure.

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
Create the single known entry point for the API.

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
            new Link("projects", lb.buildUri("/api/projects"), "GET", "List all projects"),
            new Link("tasks", lb.buildUri("/api/tasks"), "GET", "List all tasks"),
            new Link("tags", lb.buildUri("/api/tags"), "GET", "List all tags")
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
            .body("links.find { it.rel == 'users' }.href", containsString("/api/users"));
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
Implement consistent error responses following RFC 7807 Problem Details.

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

        // Log unexpected errors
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

**Additional exception mappers**:
- `ValidationExceptionMapper` for 400 errors
- `NotFoundExceptionMapper` for 404 errors
- `ConflictExceptionMapper` for 409 errors (duplicate resources)

#### Definition of Done
- [ ] ProblemDetail record created
- [ ] Exception mappers for common cases
- [ ] Consistent error format across API
- [ ] Logging for server errors

---

### TASK C-4: Caching Infrastructure
**Depends On**: C-1  
**Estimated Time**: 3-4 hours

#### Objective
Implement HTTP caching with ETags and Cache-Control.

**`CacheFilter.java`**
```java
package de.thws.kancli.adapters.in.api;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Provider
public class CacheFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, 
                      ContainerResponseContext responseContext) throws IOException {
        
        // Only cache GET requests with 200 status
        if (!"GET".equals(requestContext.getMethod()) 
            || responseContext.getStatus() != 200) {
            return;
        }

        Object entity = responseContext.getEntity();
        if (entity != null) {
            String etag = generateETag(entity);
            responseContext.getHeaders().putSingle("ETag", "\"" + etag + "\"");
            
            // Check If-None-Match
            String ifNoneMatch = requestContext.getHeaderString("If-None-Match");
            if (ifNoneMatch != null && ifNoneMatch.equals("\"" + etag + "\"")) {
                responseContext.setStatus(304);
                responseContext.setEntity(null);
                return;
            }
            
            // Set Cache-Control based on path
            String path = requestContext.getUriInfo().getPath();
            if (path.contains("/users")) {
                // User data - shorter cache, may contain sensitive info
                responseContext.getHeaders().putSingle("Cache-Control", "private, max-age=60");
            } else {
                // Other resources
                responseContext.getHeaders().putSingle("Cache-Control", "public, max-age=300");
            }
        }
    }

    private String generateETag(Object entity) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(entity.toString().getBytes());
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(entity.hashCode());
        }
    }
}
```

#### Integration Test
```java
@Test
void cacheHeadersAreSet() {
    // First request
    String etag = given()
        .when().get("/api/users")
        .then()
        .statusCode(200)
        .header("ETag", notNullValue())
        .header("Cache-Control", notNullValue())
        .extract().header("ETag");
    
    // Second request with If-None-Match
    given()
        .header("If-None-Match", etag)
        .when().get("/api/users")
        .then()
        .statusCode(304);
}
```

#### Definition of Done
- [ ] ETag generation works
- [ ] If-None-Match returns 304
- [ ] Cache-Control headers set appropriately
- [ ] Integration test passes

---

### TASK C-5: API DTOs
**Depends On**: C-1  
**Estimated Time**: 3-4 hours

#### Objective
Create request/response DTOs for all resources.

**User DTOs**:
```java
// UserRequest.java
public record UserRequest(
    String username,
    String email,
    String password
) {}

// UserResponse.java
public record UserResponse(
    Long id,
    String username,
    String email,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<Link> links
) {}
```

**Project DTOs**:
```java
// ProjectRequest.java
public record ProjectRequest(
    String name,
    String description,
    List<Long> userIds
) {}

// ProjectResponse.java  
public record ProjectResponse(
    Long id,
    String name,
    String description,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<Link> links
) {}
```

**Task DTOs**:
```java
// TaskRequest.java
public record TaskRequest(
    String title,
    String description,
    String category,
    Long projectId,
    Long assignedUserId
) {}

// TaskResponse.java
public record TaskResponse(
    Long id,
    String title,
    String description,
    String state,
    String category,
    Long projectId,
    Long assignedUserId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<Link> links
) {}

// TaskStateRequest.java
public record TaskStateRequest(String state) {}

// TaskAssignRequest.java
public record TaskAssignRequest(Long userId) {}
```

**Tag DTOs**:
```java
// TagRequest.java
public record TagRequest(String name) {}

// TagResponse.java
public record TagResponse(
    Long id,
    String name,
    List<Link> links
) {}

// TagAssignRequest.java
public record TagAssignRequest(Long tagId) {}
```

#### Definition of Done
- [ ] All request DTOs created
- [ ] All response DTOs with links field
- [ ] No domain model types exposed in DTOs

---

### TASK C-6: DTO Mappers
**Depends On**: C-5, F-3  
**Estimated Time**: 2-3 hours

#### Objective
Create mappers between domain models and API DTOs.

**`mappers/UserDtoMapper.java`**
```java
package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.adapters.in.api.dto.UserResponse;
import de.thws.kancli.application.domain.model.User;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class UserDtoMapper {

    public UserResponse toResponse(User user, LinkBuilder linkBuilder) {
        List<Link> links = List.of(
            new Link("self", linkBuilder.buildUri("/api/users/" + user.getId().value()), "GET"),
            new Link("update", linkBuilder.buildUri("/api/users/" + user.getId().value()), "PUT"),
            new Link("delete", linkBuilder.buildUri("/api/users/" + user.getId().value()), "DELETE"),
            new Link("projects", linkBuilder.buildUri("/api/users/" + user.getId().value() + "/projects"), "GET")
        );
        
        return new UserResponse(
            user.getId().value(),
            user.getUsername(),
            user.getEmail(),
            user.getCreatedAt(),
            user.getUpdatedAt(),
            links
        );
    }
}
```

Create similar mappers for Project, Task, Tag.

#### Definition of Done
- [ ] All DTO mappers created
- [ ] Links generated correctly
- [ ] No circular dependencies

---

## PHASE 2: INTEGRATION

> **Timeline**: Jan 6 - Jan 12  
> **Goal**: Wire everything together and test

---

### TASK I-1: User API Controller
**Assignee**: Emma (with Anna's services)  
**Depends On**: A-2, C-5, C-6  
**Estimated Time**: 4-5 hours

#### Objective
Implement the complete User REST controller with HATEOAS.

**`controllers/UserResource.java`**
```java
package de.thws.kancli.adapters.in.api.controllers;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import de.thws.kancli.adapters.in.api.mappers.UserDtoMapper;
import de.thws.kancli.application.domain.model.UserId;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.user.*;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import java.util.HashMap;
import java.util.Map;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject CreateUserUseCase createUser;
    @Inject GetUserUseCase getUser;
    @Inject GetAllUsersUseCase getAllUsers;
    @Inject UpdateUserUseCase updateUser;
    @Inject DeleteUserUseCase deleteUser;
    @Inject UserDtoMapper mapper;

    @GET
    public Response list(
            @QueryParam("username") String username,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size,
            @Context UriInfo uriInfo) {
        
        LinkBuilder lb = new LinkBuilder(uriInfo);
        PageRequest pageRequest = PageRequest.of(page, size);
        
        var query = new GetAllUsersUseCase.GetAllUsersQuery(username, pageRequest);
        Page<de.thws.kancli.application.domain.model.User> result = getAllUsers.execute(query);
        
        var mappedContent = result.content().stream()
            .map(u -> mapper.toResponse(u, lb))
            .toList();
        
        Map<String, String> queryParams = new HashMap<>();
        if (username != null) queryParams.put("username", username);
        
        var links = lb.paginationLinks("/api/users", result, queryParams);
        links.add(new Link("create", lb.buildUri("/api/users"), "POST"));
        
        return Response.ok(PagedResponse.from(result, mappedContent, links)).build();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id, @Context UriInfo uriInfo) {
        LinkBuilder lb = new LinkBuilder(uriInfo);
        
        Result<de.thws.kancli.application.domain.model.User> result = 
            getUser.execute(UserId.of(id));
        
        return result.getValue()
            .map(user -> Response.ok(new HypermediaResponse<>(mapper.toResponse(user, lb))).build())
            .orElseGet(() -> Response.status(404)
                .entity(ProblemDetail.of(404, "Not Found", "User not found: " + id, 
                    uriInfo.getRequestUri().toString()))
                .build());
    }

    @POST
    public Response create(UserRequest request, @Context UriInfo uriInfo) {
        LinkBuilder lb = new LinkBuilder(uriInfo);
        
        var command = new CreateUserUseCase.CreateUserCommand(
            request.username(), request.email(), request.password());
        
        Result<de.thws.kancli.application.domain.model.User> result = createUser.execute(command);
        
        return switch (result) {
            case Result.Success<de.thws.kancli.application.domain.model.User> s -> {
                var response = mapper.toResponse(s.value(), lb);
                yield Response.status(201)
                    .location(UriBuilder.fromUri(lb.buildUri("/api/users/" + s.value().getId().value())).build())
                    .entity(new HypermediaResponse<>(response))
                    .build();
            }
            case Result.Failure<de.thws.kancli.application.domain.model.User> f -> {
                int status = f.errorCode().equals(Result.ALREADY_EXISTS) ? 409 : 400;
                yield Response.status(status)
                    .entity(ProblemDetail.of(status, 
                        status == 409 ? "Conflict" : "Bad Request", 
                        f.message(), uriInfo.getRequestUri().toString()))
                    .build();
            }
        };
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, UserRequest request, @Context UriInfo uriInfo) {
        // Similar pattern to create
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id, @Context UriInfo uriInfo) {
        Result<Void> result = deleteUser.execute(UserId.of(id));
        
        return switch (result) {
            case Result.Success<Void> s -> Response.noContent().build();
            case Result.Failure<Void> f -> Response.status(404)
                .entity(ProblemDetail.of(404, "Not Found", f.message(), 
                    uriInfo.getRequestUri().toString()))
                .build();
        };
    }
}
```

#### Integration Tests Required
- GET /api/users - list with pagination
- GET /api/users?username=xxx - filtering
- GET /api/users/{id} - found and not found
- POST /api/users - success, duplicate, validation error
- PUT /api/users/{id} - success, not found
- DELETE /api/users/{id} - success, not found
- Verify all responses contain valid hypermedia links

#### Definition of Done
- [ ] All CRUD endpoints work
- [ ] Filtering and pagination work
- [ ] HATEOAS links in all responses
- [ ] Proper HTTP status codes
- [ ] Integration tests pass

---

### TASK I-2: Project API Controller
**Assignee**: Emma  
**Depends On**: A-3, C-5, C-6  
**Estimated Time**: 5-6 hours

Similar pattern to User API, with additional endpoints:
- GET /api/projects/{id}/users
- POST /api/projects/{id}/users
- DELETE /api/projects/{id}/users/{userId}
- GET /api/projects/{id}/tasks

---

### TASK I-3: Task API Controller
**Assignee**: Emma  
**Depends On**: A-4, C-5, C-6  
**Estimated Time**: 5-6 hours

Endpoints:
- Standard CRUD
- POST /api/tasks/{id}/assign
- DELETE /api/tasks/{id}/assign
- POST /api/tasks/{id}/state
- GET /api/tasks/{id}/tags
- POST /api/tasks/{id}/tags
- DELETE /api/tasks/{id}/tags/{tagId}

---

### TASK I-4: Tag API Controller
**Assignee**: Emma  
**Depends On**: A-5, C-5, C-6  
**Estimated Time**: 3-4 hours

Endpoints:
- GET /api/tags
- POST /api/tags
- GET /api/tags/{id}
- DELETE /api/tags/{id}
- GET /api/tags/{id}/tasks

---

### TASK I-5: End-to-End Integration Tests
**Assignee**: All  
**Depends On**: I-1, I-2, I-3, I-4  
**Estimated Time**: 4-6 hours

#### Objective
Test complete user journeys via hypermedia navigation only.

**Test Scenarios**:
1. **Complete Kanban Journey**:
    - Start at /api
    - Follow link to create user
    - Follow link to create project
    - Follow link to assign user to project
    - Follow link to create task
    - Follow link to assign task to user
    - Follow link to move task to IN_PROGRESS
    - Follow link to move task to DONE
    - Follow link to add tag

2. **Pagination Journey**:
    - Create 25 users
    - Navigate through all pages using only hypermedia links

3. **Error Scenarios**:
    - Verify proper error responses for all failure cases

---

### TASK I-6: Docker Configuration
**Assignee**: Daniel  
**Depends On**: I-5  
**Estimated Time**: 3-4 hours

**`src/test/docker/Dockerfile`**
```dockerfile
# Build stage
FROM maven:3.9-eclipse-temurin-22 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Runtime stage
FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /app/target/quarkus-app/lib/ ./lib/
COPY --from=build /app/target/quarkus-app/*.jar ./
COPY --from=build /app/target/quarkus-app/app/ ./app/
COPY --from=build /app/target/quarkus-app/quarkus/ ./quarkus/

EXPOSE 8080
ENV JAVA_OPTS="-Xmx256m"

HEALTHCHECK --interval=10s --timeout=3s --start-period=30s \
  CMD curl -f http://localhost:8080/api || exit 1

ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
```

**`pom-docker.xml`** - Configure docker-maven-plugin for integration tests.

#### Definition of Done
- [ ] `mvn -f pom-docker.xml clean verify` works from clean checkout
- [ ] Container builds successfully
- [ ] Integration tests run against container
- [ ] Health check endpoint works

---

## PHASE 3: FINALIZATION

> **Timeline**: Jan 13 - Jan 17  
> **Goal**: Documentation, polish, video

---

### TASK F-1: README Documentation
**Assignee**: All  
**Estimated Time**: 2-3 hours

Contents:
- Project overview
- Architecture diagram (ASCII)
- Prerequisites
- Build and run instructions
- API endpoint summary
- Test execution
- Docker usage

---

### TASK F-2: Portfolio 04 Document (LaTeX)
**Assignee**: All  
**Estimated Time**: 4-6 hours

Follow the rubric from bs_2025ws_portfolio_04.pdf:
1. Project introduction
2. Hexagonal architecture explanation
3. REST/HATEOAS implementation
4. Implementation details
5. Testing strategy
6. Learning outcomes

---

### TASK F-3: Screencast Video
**Assignee**: Rotating  
**Estimated Time**: 2-3 hours

5-minute video covering:
- Architecture overview
- Running tests
- Demo of API
- Code walkthrough

---

## Quick Reference: Who Does What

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
| Documentation | All | F-1, F-2, F-3 |

---

## Communication Protocol for Async Work

1. **Daily (optional)**: Quick status update in group chat
2. **Blocking Issues**: Immediately notify in chat with "BLOCKED:" prefix
3. **Interface Changes**: PRs require review from affected stream owner
4. **Merge Order**: Foundation → Parallel streams (any order) → Integration

## Branch Naming
- `feature/f-1-scaffolding`
- `feature/a-2-user-service`
- `feature/b-1-jpa-entities`
- `feature/c-1-hateoas`
- `feature/i-1-user-api`

## Commit Message Format (resin)
```
feat(domain): add User entity with validation
fix(persistence): correct pagination calculation
test(api): add user endpoint integration tests
docs: update README with build instructions
```