# KanCLI: Implementation Examples

## C-5: API DTOs

### Request DTOs

```java
package de.thws.kancli.adapters.in.api.dto;

public class CreateUserRequest {
	private String username;
	private String email;
	private String password;

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

public class UpdateUserRequest {
	private String username;
	private String email;
	private String password;

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

import java.util.List;

public class CreateProjectRequest {
	private String name;
	private String description;
	private List<Long> initialUserIds;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public List<Long> getInitialUserIds() { return initialUserIds; }
	public void setInitialUserIds(List<Long> initialUserIds) { this.initialUserIds = initialUserIds; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

public class CreateTaskRequest {
	private String title;
	private String description;
	private String category;
	private Long projectId;
	private Long assignedUserId;

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public Long getProjectId() { return projectId; }
	public void setProjectId(Long projectId) { this.projectId = projectId; }
	public Long getAssignedUserId() { return assignedUserId; }
	public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

public class CreateTagRequest {
	private String name;

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
}
```

### Response Data DTOs

```java
package de.thws.kancli.adapters.in.api.dto;

import java.time.Instant;

public class UserData {
	private Long id;
	private String username;
	private String email;
	private Instant createdAt;
	private Instant updatedAt;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
	public Instant getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

import java.time.Instant;

public class ProjectData {
	private Long id;
	private String name;
	private String description;
	private Instant createdAt;
	private Instant updatedAt;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
	public Instant getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

import java.time.Instant;

public class TaskData {
	private Long id;
	private String title;
	private String description;
	private String state;
	private String category;
	private Long projectId;
	private Long assignedUserId;
	private Instant createdAt;
	private Instant updatedAt;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getState() { return state; }
	public void setState(String state) { this.state = state; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public Long getProjectId() { return projectId; }
	public void setProjectId(Long projectId) { this.projectId = projectId; }
	public Long getAssignedUserId() { return assignedUserId; }
	public void setAssignedUserId(Long assignedUserId) { this.assignedUserId = assignedUserId; }
	public Instant getCreatedAt() { return createdAt; }
	public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
	public Instant getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
```

```java
package de.thws.kancli.adapters.in.api.dto;

public class TagData {
	private Long id;
	private String name;

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
}
```

---

## C-6: DTO Mappers

```java
package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateUserRequest;
import de.thws.kancli.adapters.in.api.dto.UserData;
import de.thws.kancli.application.domain.model.User;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserDtoMapper {

	public UserData toDto(User user) {
		if (user == null) return null;
		UserData dto = new UserData();
		dto.setId(user.getId());
		dto.setUsername(user.getUsername());
		dto.setEmail(user.getEmail());
		dto.setCreatedAt(user.getCreatedAt());
		dto.setUpdatedAt(user.getUpdatedAt());
		return dto;
	}

	public User toDomain(CreateUserRequest request) {
		if (request == null) return null;
		User user = new User();
		user.setUsername(request.getUsername());
		user.setEmail(request.getEmail());
		return user;
	}
}
```

```java
package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateProjectRequest;
import de.thws.kancli.adapters.in.api.dto.ProjectData;
import de.thws.kancli.application.domain.model.Project;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProjectDtoMapper {

	public ProjectData toDto(Project project) {
		if (project == null) return null;
		ProjectData dto = new ProjectData();
		dto.setId(project.getId());
		dto.setName(project.getName());
		dto.setDescription(project.getDescription());
		dto.setCreatedAt(project.getCreatedAt());
		dto.setUpdatedAt(project.getUpdatedAt());
		return dto;
	}

	public Project toDomain(CreateProjectRequest request) {
		if (request == null) return null;
		Project project = new Project();
		project.setName(request.getName());
		project.setDescription(request.getDescription());
		return project;
	}
}
```

```java
package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateTaskRequest;
import de.thws.kancli.adapters.in.api.dto.TaskData;
import de.thws.kancli.application.domain.model.Task;
import de.thws.kancli.application.domain.model.TaskCategory;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskDtoMapper {

	public TaskData toDto(Task task) {
		if (task == null) return null;
		TaskData dto = new TaskData();
		dto.setId(task.getId());
		dto.setTitle(task.getTitle());
		dto.setDescription(task.getDescription());
		dto.setState(task.getState().name());
		dto.setCategory(task.getCategory().name());
		dto.setProjectId(task.getProjectId());
		dto.setAssignedUserId(task.getAssignedUserId());
		dto.setCreatedAt(task.getCreatedAt());
		dto.setUpdatedAt(task.getUpdatedAt());
		return dto;
	}

	public Task toDomain(CreateTaskRequest request) {
		if (request == null) return null;
		Task task = new Task();
		task.setTitle(request.getTitle());
		task.setDescription(request.getDescription());
		task.setCategory(TaskCategory.valueOf(request.getCategory()));
		task.setProjectId(request.getProjectId());
		task.setAssignedUserId(request.getAssignedUserId());
		return task;
	}
}
```

```java
package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateTagRequest;
import de.thws.kancli.adapters.in.api.dto.TagData;
import de.thws.kancli.application.domain.model.Tag;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TagDtoMapper {

	public TagData toDto(Tag tag) {
		if (tag == null) return null;
		TagData dto = new TagData();
		dto.setId(tag.getId());
		dto.setName(tag.getName());
		return dto;
	}

	public Tag toDomain(CreateTagRequest request) {
		if (request == null) return null;
		Tag tag = new Tag();
		tag.setName(request.getName());
		return tag;
	}
}
```

---

## I-1: User Controller (Example for I-1 through I-4)

```java
package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import de.thws.kancli.adapters.in.api.mappers.UserDtoMapper;
import de.thws.kancli.application.port.in.UserUseCase;
import de.thws.kancli.application.domain.model.User;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import java.net.URI;
import java.util.List;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserController {

	@Inject
	UserUseCase userUseCase;

	@Inject
	UserDtoMapper mapper;

	@GET
	public Response listUsers(
			@QueryParam("page") @DefaultValue("0") int page,
			@QueryParam("size") @DefaultValue("20") int size,
			@QueryParam("username") String username,
			@Context UriInfo uriInfo) {

		var users = userUseCase.findAll(page, size, username);
		long total = userUseCase.count(username);

		LinkBuilder lb = new LinkBuilder(uriInfo);
		List<UserData> content = users.stream().map(mapper::toDto).toList();

		PagedResponse<UserData> response = new PagedResponse<>();
		response.setContent(content);
		response.setPage(page);
		response.setSize(size);
		response.setTotalElements(total);
		response.setTotalPages((int) Math.ceil((double) total / size));
		response.setLinks(buildCollectionLinks(lb, page, size, response.getTotalPages()));

		return Response.ok(response).build();
	}

	@POST
	public Response createUser(CreateUserRequest request, @Context UriInfo uriInfo) {
		User user = mapper.toDomain(request);
		user = userUseCase.create(user, request.getPassword());

		LinkBuilder lb = new LinkBuilder(uriInfo);
		HypermediaResponse<UserData> response = new HypermediaResponse<>();
		response.setData(mapper.toDto(user));
		response.setLinks(buildItemLinks(lb, user.getId()));

		URI location = lb.buildUri(APIPath.BASE, APIPath.USER, String.valueOf(user.getId()));
		return Response.created(location).entity(response).build();
	}

	@GET
	@Path("/{id}")
	public Response getUser(@PathParam("id") Long id, @Context UriInfo uriInfo) {
		User user = userUseCase.findById(id)
				.orElseThrow(() -> new NotFoundException("User not found: " + id));

		LinkBuilder lb = new LinkBuilder(uriInfo);
		HypermediaResponse<UserData> response = new HypermediaResponse<>();
		response.setData(mapper.toDto(user));
		response.setLinks(buildItemLinks(lb, id));

		return Response.ok(response).build();
	}

	@PUT
	@Path("/{id}")
	public Response updateUser(
			@PathParam("id") Long id,
			UpdateUserRequest request,
			@Context UriInfo uriInfo) {

		User user = userUseCase.findById(id)
				.orElseThrow(() -> new NotFoundException("User not found: " + id));

		if (request.getUsername() != null) user.setUsername(request.getUsername());
		if (request.getEmail() != null) user.setEmail(request.getEmail());

		user = userUseCase.update(user, request.getPassword());

		LinkBuilder lb = new LinkBuilder(uriInfo);
		HypermediaResponse<UserData> response = new HypermediaResponse<>();
		response.setData(mapper.toDto(user));
		response.setLinks(buildItemLinks(lb, id));

		return Response.ok(response).build();
	}

	@DELETE
	@Path("/{id}")
	public Response deleteUser(@PathParam("id") Long id) {
		userUseCase.delete(id);
		return Response.noContent().build();
	}

	private List<Link> buildCollectionLinks(LinkBuilder lb, int page, int size, int totalPages) {
		List<Link> links = new java.util.ArrayList<>();
		links.add(new Link("self", lb.buildUri(APIPath.BASE, APIPath.USER), Method.GET));
		links.add(new Link("create-user", lb.buildUri(APIPath.BASE, APIPath.USER), Method.POST));

		if (page > 0) {
			links.add(new Link("first", lb.buildPageUri(APIPath.BASE, APIPath.USER, 0, size), Method.GET));
			links.add(new Link("prev", lb.buildPageUri(APIPath.BASE, APIPath.USER, page - 1, size), Method.GET));
		}
		if (page < totalPages - 1) {
			links.add(new Link("next", lb.buildPageUri(APIPath.BASE, APIPath.USER, page + 1, size), Method.GET));
			links.add(new Link("last", lb.buildPageUri(APIPath.BASE, APIPath.USER, totalPages - 1, size), Method.GET));
		}
		return links;
	}

	private List<Link> buildItemLinks(LinkBuilder lb, Long id) {
		String idStr = String.valueOf(id);
		return List.of(
				new Link("self", lb.buildUri(APIPath.BASE, APIPath.USER, idStr), Method.GET),
				new Link("update", lb.buildUri(APIPath.BASE, APIPath.USER, idStr), Method.PUT),
				new Link("delete", lb.buildUri(APIPath.BASE, APIPath.USER, idStr), Method.DELETE),
				new Link("users", lb.buildUri(APIPath.BASE, APIPath.USER), Method.GET)
		);
	}
}
```

---

## I-5: Integration Tests

### User Controller Integration Test

```java
package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class UserControllerIT {

	@Test
	void createAndGetUser() {
		String userId = given()
				.contentType("application/json")
				.body("""
					{"username": "testuser", "email": "test@example.com", "password": "password123"}
				""")
				.when().post(APIPath.BASE.path() + APIPath.USER.path())
				.then()
				.statusCode(201)
				.header("Location", containsString("/api/users/"))
				.body("data.username", equalTo("testuser"))
				.body("data.email", equalTo("test@example.com"))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/users/"))
				.extract().path("data.id").toString();

		given()
				.when().get(APIPath.BASE.path() + APIPath.USER.path() + "/" + userId)
				.then()
				.statusCode(200)
				.body("data.username", equalTo("testuser"))
				.body("links.find { it.rel == 'update' }.method", equalTo("PUT"))
				.body("links.find { it.rel == 'delete' }.method", equalTo("DELETE"));
	}

	@Test
	void listUsersWithPagination() {
		given()
				.queryParam("page", 0)
				.queryParam("size", 10)
				.when().get(APIPath.BASE.path() + APIPath.USER.path())
				.then()
				.statusCode(200)
				.body("page", equalTo(0))
				.body("size", equalTo(10))
				.body("links.find { it.rel == 'self' }", notNullValue())
				.body("links.find { it.rel == 'create-user' }", notNullValue());
	}

	@Test
	void updateUser() {
		String userId = given()
				.contentType("application/json")
				.body("""
					{"username": "original", "email": "original@example.com", "password": "password123"}
				""")
				.when().post(APIPath.BASE.path() + APIPath.USER.path())
				.then()
				.statusCode(201)
				.extract().path("data.id").toString();

		given()
				.contentType("application/json")
				.body("""
					{"username": "updated"}
				""")
				.when().put(APIPath.BASE.path() + APIPath.USER.path() + "/" + userId)
				.then()
				.statusCode(200)
				.body("data.username", equalTo("updated"))
				.body("data.email", equalTo("original@example.com"));
	}

	@Test
	void deleteUser() {
		String userId = given()
				.contentType("application/json")
				.body("""
					{"username": "todelete", "email": "delete@example.com", "password": "password123"}
				""")
				.when().post(APIPath.BASE.path() + APIPath.USER.path())
				.then()
				.statusCode(201)
				.extract().path("data.id").toString();

		given()
				.when().delete(APIPath.BASE.path() + APIPath.USER.path() + "/" + userId)
				.then()
				.statusCode(204);

		given()
				.when().get(APIPath.BASE.path() + APIPath.USER.path() + "/" + userId)
				.then()
				.statusCode(404);
	}

	@Test
	void filterUsersByUsername() {
		given()
				.contentType("application/json")
				.body("""
					{"username": "filtertest", "email": "filter@example.com", "password": "password123"}
				""")
				.when().post(APIPath.BASE.path() + APIPath.USER.path());

		given()
				.queryParam("username", "filter")
				.when().get(APIPath.BASE.path() + APIPath.USER.path())
				.then()
				.statusCode(200)
				.body("content.find { it.username == 'filtertest' }", notNullValue());
	}
}
```

### HATEOAS Navigation Test

```java
package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class HateoasNavigationIT {

	@Test
	void navigateEntireApiViaLinks() {
		Response entryPoint = given()
				.when().get("/api")
				.then()
				.statusCode(200)
				.extract().response();

		String usersLink = entryPoint.path("links.find { it.rel == 'users' }.href");
		String createUserLink = entryPoint.path("links.find { it.rel == 'create-user' }.href");
		String projectsLink = entryPoint.path("links.find { it.rel == 'projects' }.href");
		String tasksLink = entryPoint.path("links.find { it.rel == 'tasks' }.href");
		String tagsLink = entryPoint.path("links.find { it.rel == 'tags' }.href");

		assertNotNull(usersLink);
		assertNotNull(createUserLink);
		assertNotNull(projectsLink);
		assertNotNull(tasksLink);
		assertNotNull(tagsLink);

		given().when().get(usersLink).then().statusCode(200);
		given().when().get(projectsLink).then().statusCode(200);
		given().when().get(tasksLink).then().statusCode(200);
		given().when().get(tagsLink).then().statusCode(200);
	}

	@Test
	void completeUserJourneyViaHypermedia() {
		Response entryPoint = given().when().get("/api").then().extract().response();
		String createUserLink = entryPoint.path("links.find { it.rel == 'create-user' }.href");

		Response createResponse = given()
				.contentType("application/json")
				.body("""
					{"username": "hateoas_user", "email": "hateoas@example.com", "password": "password123"}
				""")
				.when().post(createUserLink)
				.then()
				.statusCode(201)
				.extract().response();

		String selfLink = createResponse.path("links.find { it.rel == 'self' }.href");
		String updateLink = createResponse.path("links.find { it.rel == 'update' }.href");
		String deleteLink = createResponse.path("links.find { it.rel == 'delete' }.href");

		given()
				.when().get(selfLink)
				.then()
				.statusCode(200)
				.body("data.username", equalTo("hateoas_user"));

		given()
				.contentType("application/json")
				.body("""
					{"username": "hateoas_updated"}
				""")
				.when().put(updateLink)
				.then()
				.statusCode(200)
				.body("data.username", equalTo("hateoas_updated"));

		given()
				.when().delete(deleteLink)
				.then()
				.statusCode(204);
	}

	@Test
	void projectTaskWorkflowViaHypermedia() {
		Response entryPoint = given().when().get("/api").then().extract().response();

		String createProjectLink = entryPoint.path("links.find { it.rel == 'create-project' }.href");
		Response projectResponse = given()
				.contentType("application/json")
				.body("""
					{"name": "Test Project", "description": "Integration test project"}
				""")
				.when().post(createProjectLink)
				.then()
				.statusCode(201)
				.extract().response();

		Long projectId = Long.valueOf(projectResponse.path("data.id").toString());

		String createTaskLink = entryPoint.path("links.find { it.rel == 'create-task' }.href");
		Response taskResponse = given()
				.contentType("application/json")
				.body(String.format("""
					{"title": "Test Task", "category": "FEATURE", "projectId": %d}
				""", projectId))
				.when().post(createTaskLink)
				.then()
				.statusCode(201)
				.body("data.state", equalTo("TODO"))
				.extract().response();

		String taskSelfLink = taskResponse.path("links.find { it.rel == 'self' }.href");

		given()
				.when().get(taskSelfLink)
				.then()
				.statusCode(200)
				.body("data.title", equalTo("Test Task"))
				.body("links.find { it.rel == 'update-state' }", notNullValue());
	}
}
```