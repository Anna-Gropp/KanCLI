# KanCLI: Remaining Tasks

## PHASE 1: PARALLEL DEVELOPMENT (Continued)

### TASK C-5: API DTOs
**Depends On**: C-1, F-3  
**Estimated Time**: 2-3 hours

#### Objective
Create all request/response DTOs for the API layer.

#### Files to Create
- `dto/CreateUserRequest.java`
- `dto/UpdateUserRequest.java`
- `dto/UserData.java`
- `dto/CreateProjectRequest.java`
- `dto/UpdateProjectRequest.java`
- `dto/ProjectData.java`
- `dto/CreateTaskRequest.java`
- `dto/UpdateTaskRequest.java`
- `dto/TaskData.java`
- `dto/CreateTagRequest.java`
- `dto/TagData.java`

#### Definition of Done
- [ ] All request DTOs created with validation annotations
- [ ] All response data DTOs created
- [ ] DTOs match OpenAPI specification

---

### TASK C-6: DTO Mappers
**Depends On**: C-5, F-3  
**Estimated Time**: 2 hours

#### Objective
Create mappers to convert between domain models and API DTOs.

#### Files to Create
- `mappers/UserDtoMapper.java`
- `mappers/ProjectDtoMapper.java`
- `mappers/TaskDtoMapper.java`
- `mappers/TagDtoMapper.java`

#### Definition of Done
- [ ] Mappers convert domain → DTO correctly
- [ ] Mappers convert request DTO → domain correctly
- [ ] Null handling is consistent

---

## PHASE 2: INTEGRATION

### TASK I-1: User Controller
**Depends On**: C-1 through C-6, A-1  
**Estimated Time**: 4-5 hours

#### Objective
Implement User REST controller with full HATEOAS support.

#### Endpoints
- `GET /api/users` - List users (paginated, filterable)
- `POST /api/users` - Create user
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

#### Definition of Done
- [ ] All endpoints implemented
- [ ] HATEOAS links included in responses
- [ ] Pagination working
- [ ] Filter by username working
- [ ] Integration tests passing

---

### TASK I-2: Project Controller
**Depends On**: C-1 through C-6, A-2  
**Estimated Time**: 4-5 hours

#### Objective
Implement Project REST controller with user assignment.

#### Endpoints
- `GET /api/projects` - List projects (paginated, filterable)
- `POST /api/projects` - Create project
- `GET /api/projects/{id}` - Get project by ID
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project
- `GET /api/projects/{id}/users` - List project users
- `POST /api/projects/{id}/users` - Add user to project
- `DELETE /api/projects/{id}/users/{userId}` - Remove user from project

#### Definition of Done
- [ ] All endpoints implemented
- [ ] User assignment working
- [ ] HATEOAS links for navigation
- [ ] Integration tests passing

---

### TASK I-3: Task Controller
**Depends On**: C-1 through C-6, A-3  
**Estimated Time**: 5-6 hours

#### Objective
Implement Task REST controller with state transitions and tag management.

#### Endpoints
- `GET /api/tasks` - List tasks (paginated, filterable by state/category/project)
- `POST /api/tasks` - Create task
- `GET /api/tasks/{id}` - Get task by ID
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task
- `PATCH /api/tasks/{id}/state` - Update task state
- `GET /api/tasks/{id}/tags` - List task tags
- `POST /api/tasks/{id}/tags` - Add tag to task
- `DELETE /api/tasks/{id}/tags/{tagId}` - Remove tag from task

#### Definition of Done
- [ ] All endpoints implemented
- [ ] State transitions validated
- [ ] Tag management working
- [ ] HATEOAS links for all actions
- [ ] Integration tests passing

---

### TASK I-4: Tag Controller
**Depends On**: C-1 through C-6, A-4  
**Estimated Time**: 2-3 hours

#### Objective
Implement Tag REST controller.

#### Endpoints
- `GET /api/tags` - List tags (paginated)
- `POST /api/tags` - Create tag
- `GET /api/tags/{id}` - Get tag by ID
- `DELETE /api/tags/{id}` - Delete tag

#### Definition of Done
- [ ] All endpoints implemented
- [ ] HATEOAS links included
- [ ] Integration tests passing

---

### TASK I-5: End-to-End Integration Tests
**Depends On**: I-1 through I-4  
**Estimated Time**: 4-6 hours

#### Objective
Test complete user journeys via hypermedia navigation only.

#### Test Scenarios
1. **User Journey**: Create user → Update user → Delete user
2. **Project Journey**: Create project → Add users → Create tasks → Complete workflow
3. **Task Workflow**: Create task → Assign user → Add tags → Progress through states → Complete
4. **Navigation Test**: Start at `/api` → Navigate to all resources using only links

#### Definition of Done
- [ ] All journeys tested
- [ ] Tests navigate via hypermedia only (no hardcoded URLs except `/api`)
- [ ] Tests verify link presence and correctness
- [ ] All tests pass with H2

---

## PHASE 3: FINALIZATION

### Documentation Tasks (F-DOC-1, F-DOC-2, F-DOC-3)

Complete README, LaTeX report, and screencast video as per Portfolio 03 and 04 requirements.

---

## Quick Reference

| Component | Owner  | Key Tasks |
|-----------|--------|-----------|
| API DTOs | Daniel | C-5 |
| DTO Mappers | Daniel | C-6 |
| User Controller | Daniel | I-1 |
| Project Controller | Daniel | I-2 |
| Task Controller | Daniel | I-3 |
| Tag Controller | Daniel | I-4 |
| Integration Tests | All    | I-5 |
| Documentation | All    | F-DOC-1, F-DOC-2, F-DOC-3 |

---

## Critical Reminders

### Database Configuration
- **H2** is used for testing
- Connection configured in `application.properties`
- Schema auto-generated via Hibernate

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
- [ ] At least 1-to-n relationship (Project → Tasks)

### Portfolio 04 Sections
1. Project Introduction
2. Software Architecture (hexagonal explanation)
3. API Technology (REST/HATEOAS)
4. Implementation Details
5. Testing Strategy
6. Learning Outcomes