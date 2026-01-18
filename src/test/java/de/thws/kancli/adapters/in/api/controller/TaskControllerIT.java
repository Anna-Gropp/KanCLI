package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.dto.*;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TaskControllerIT {

	private static final String BASE_PATH = APIPath.Path.BASE + APIPath.Path.TASK;
	private static final String PROJECT_PATH = APIPath.Path.BASE + APIPath.Path.PROJECT;
	private static final String USER_PATH = APIPath.Path.BASE + APIPath.Path.USER;
	private static final String TAG_PATH = APIPath.Path.BASE + APIPath.Path.TAG;

	private static Long createdProjectId;
	private static Long createdUserId;
	private static Long createdTaskId;
	private static Long createdTagId;

	@Test
	@Order(1)
	void setup_createProjectAndUser() {
		// Create project
		CreateProjectRequest projectRequest = new CreateProjectRequest(
				"Task Test Project",
				"Project for task tests",
				null
		);

		String projectLocation = given()
				.contentType(ContentType.JSON)
				.body(projectRequest)
				.when()
				.post(PROJECT_PATH)
				.then()
				.statusCode(201)
				.extract()
				.header("Location");

		createdProjectId = Long.parseLong(projectLocation.substring(projectLocation.lastIndexOf("/") + 1));

		// Create user
		CreateUserRequest userRequest = new CreateUserRequest(
				"taskuser",
				"taskuser@example.com",
				"password123"
		);

		String userLocation = given()
				.contentType(ContentType.JSON)
				.body(userRequest)
				.when()
				.post(USER_PATH)
				.then()
				.statusCode(201)
				.extract()
				.header("Location");

		createdUserId = Long.parseLong(userLocation.substring(userLocation.lastIndexOf("/") + 1));
	}

	@Test
	@Order(2)
	void createTask_shouldReturn201WithLocationAndLinks() {
		CreateTaskRequest request = new CreateTaskRequest(
				"Test Task",
				"Task description",
				"FEATURE",
				createdProjectId,
				createdUserId
		);

		String location = given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("data.title", equalTo("Test Task"))
				.body("data.description", equalTo("Task description"))
				.body("data.state", equalTo("TODO"))
				.body("data.category", equalTo("FEATURE"))
				.body("data.projectId", equalTo(createdProjectId.intValue()))
				.body("data.assignedUserId", equalTo(createdUserId.intValue()))
				.body("data.id", notNullValue())
				.body("links.size()", equalTo(8))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tasks/"))
				.body("links.find { it.rel == 'self' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/tasks/"))
				.body("links.find { it.rel == 'update' }.method", equalTo("PUT"))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/tasks/"))
				.body("links.find { it.rel == 'delete' }.method", equalTo("DELETE"))
				.body("links.find { it.rel == 'update-state' }.href", containsString("/api/tasks/"))
				.body("links.find { it.rel == 'update-state' }.method", equalTo("PATCH"))
				.body("links.find { it.rel == 'tags' }.href", containsString("/api/tasks/"))
				.body("links.find { it.rel == 'tags' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'add-tag' }.href", containsString("/api/tasks/"))
				.body("links.find { it.rel == 'add-tag' }.method", equalTo("POST"))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/tasks"))
				.body("links.find { it.rel == 'collection' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'project' }.href", containsString("/api/projects/" + createdProjectId))
				.body("links.find { it.rel == 'project' }.method", equalTo("GET"))
				.extract()
				.header("Location");

		createdTaskId = Long.parseLong(location.substring(location.lastIndexOf("/") + 1));
	}

	@Test
	@Order(3)
	void createTask_withInvalidProject_shouldReturn404() {
		CreateTaskRequest request = new CreateTaskRequest(
				"Test Task",
				"Task description",
				"FEATURE",
				999999L,
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(4)
	void createTask_withInvalidCategory_shouldReturn400() {
		CreateTaskRequest request = new CreateTaskRequest(
				"Test Task",
				"Task description",
				"INVALID_CATEGORY",
				createdProjectId,
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(400)
				.body("error", notNullValue());
	}

	@Test
	@Order(5)
	void listTasks_shouldReturnPaginatedResponse() {
		given()
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content", notNullValue())
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("page", equalTo(0))
				.body("size", equalTo(20))
				.body("totalElements", greaterThanOrEqualTo(1))
				.body("links", notNullValue())
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tasks"))
				.body("links.find { it.rel == 'first' }.href", containsString("/api/tasks"))
				.body("links.find { it.rel == 'create' }.href", containsString("/api/tasks"))
				.body("links.find { it.rel == 'create' }.method", equalTo("POST"));
	}

	@Test
	@Order(6)
	void listTasks_withStateFilter_shouldReturnFilteredResults() {
		given()
				.queryParam("state", "TODO")
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("content[0].state", equalTo("TODO"));
	}

	@Test
	@Order(7)
	void listTasks_withCategoryFilter_shouldReturnFilteredResults() {
		given()
				.queryParam("category", "FEATURE")
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("content[0].category", equalTo("FEATURE"));
	}

	@Test
	@Order(8)
	void listTasks_withProjectFilter_shouldReturnFilteredResults() {
		given()
				.queryParam("projectId", createdProjectId)
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("content[0].projectId", equalTo(createdProjectId.intValue()));
	}

	@Test
	@Order(9)
	void listTasks_withInvalidState_shouldReturn400() {
		given()
				.queryParam("state", "INVALID_STATE")
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(400)
				.body("error", notNullValue());
	}

	@Test
	@Order(10)
	void getTaskById_shouldReturnTaskWithLinks() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", createdTaskId)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(createdTaskId.intValue()))
				.body("data.title", equalTo("Test Task"))
				.body("data.description", equalTo("Task description"))
				.body("data.state", equalTo("TODO"))
				.body("data.category", equalTo("FEATURE"))
				.body("data.createdAt", notNullValue())
				.body("links.size()", equalTo(8))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tasks/" + createdTaskId))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/tasks/" + createdTaskId))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/tasks/" + createdTaskId))
				.body("links.find { it.rel == 'update-state' }.href", containsString("/api/tasks/" + createdTaskId + "/state"))
				.body("links.find { it.rel == 'tags' }.href", containsString("/api/tasks/" + createdTaskId + "/tags"))
				.body("links.find { it.rel == 'project' }.href", containsString("/api/projects/" + createdProjectId));
	}

	@Test
	@Order(11)
	void getTaskById_nonExistent_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(12)
	void updateTask_shouldReturnUpdatedTask() {
		UpdateTaskRequest request = new UpdateTaskRequest(
				"Updated Task",
				"Updated description",
				"BUG"
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", createdTaskId)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(createdTaskId.intValue()))
				.body("data.title", equalTo("Updated Task"))
				.body("data.description", equalTo("Updated description"))
				.body("data.category", equalTo("BUG"))
				.body("links.size()", equalTo(8));
	}

	@Test
	@Order(13)
	void updateTask_nonExistent_shouldReturn404() {
		UpdateTaskRequest request = new UpdateTaskRequest(
				"Updated Task",
				"Updated description",
				"BUG"
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(14)
	void updateTaskState_shouldReturnUpdatedTask() {
		UpdateTaskStateRequest request = new UpdateTaskStateRequest("IN_PROGRESS");

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.patch(BASE_PATH + "/{id}/state", createdTaskId)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(createdTaskId.intValue()))
				.body("data.state", equalTo("IN_PROGRESS"))
				.body("links.size()", equalTo(8));
	}

	@Test
	@Order(15)
	void updateTaskState_withInvalidState_shouldReturn400() {
		UpdateTaskStateRequest request = new UpdateTaskStateRequest("INVALID_STATE");

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.patch(BASE_PATH + "/{id}/state", createdTaskId)
				.then()
				.statusCode(400)
				.body("error", notNullValue());
	}

	@Test
	@Order(16)
	void setup_createTag() {
		CreateTagRequest tagRequest = new CreateTagRequest("urgent");

		String tagLocation = given()
				.contentType(ContentType.JSON)
				.body(tagRequest)
				.when()
				.post(TAG_PATH)
				.then()
				.statusCode(201)
				.extract()
				.header("Location");

		createdTagId = Long.parseLong(tagLocation.substring(tagLocation.lastIndexOf("/") + 1));
	}

	@Test
	@Order(17)
	void getTaskTags_shouldReturnEmptyList() {
		given()
				.when()
				.get(BASE_PATH + "/{id}/tags", createdTaskId)
				.then()
				.statusCode(200)
				.body("data", notNullValue())
				.body("data.size()", equalTo(0))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tasks/" + createdTaskId + "/tags"))
				.body("links.find { it.rel == 'add-tag' }.href", containsString("/api/tasks/" + createdTaskId + "/tags"))
				.body("links.find { it.rel == 'add-tag' }.method", equalTo("POST"))
				.body("links.find { it.rel == 'task' }.href", containsString("/api/tasks/" + createdTaskId));
	}

	@Test
	@Order(18)
	void addTagToTask_shouldReturn201() {
		AddTagToTaskRequest request = new AddTagToTaskRequest(createdTagId);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH + "/{id}/tags", createdTaskId)
				.then()
				.statusCode(201)
				.body("data.taskId", equalTo(createdTaskId.intValue()))
				.body("data.tagId", equalTo(createdTagId.intValue()))
				.body("links.find { it.rel == 'self' }", notNullValue())
				.body("links.find { it.rel == 'tag' }", notNullValue())
				.body("links.find { it.rel == 'task' }", notNullValue());
	}

	@Test
	@Order(19)
	void addTagToTask_duplicate_shouldReturn409() {
		AddTagToTaskRequest request = new AddTagToTaskRequest(createdTagId);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH + "/{id}/tags", createdTaskId)
				.then()
				.statusCode(409)
				.body("error", notNullValue());
	}

	@Test
	@Order(20)
	void getTaskTags_shouldReturnTagsList() {
		given()
				.when()
				.get(BASE_PATH + "/{id}/tags", createdTaskId)
				.then()
				.statusCode(200)
				.body("data", notNullValue())
				.body("data.size()", equalTo(1))
				.body("data[0].data.id", equalTo(createdTagId.intValue()))
				.body("data[0].data.name", equalTo("urgent"))
				.body("data[0].links.find { it.rel == 'self' }", notNullValue())
				.body("data[0].links.find { it.rel == 'remove' }", notNullValue())
				.body("data[0].links.find { it.rel == 'tag' }", notNullValue())
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tasks/" + createdTaskId + "/tags"))
				.body("links.find { it.rel == 'add-tag' }.href", containsString("/api/tasks/" + createdTaskId + "/tags"))
				.body("links.find { it.rel == 'task' }.href", containsString("/api/tasks/" + createdTaskId));
	}

	@Test
	@Order(21)
	void removeTagFromTask_shouldReturn204() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}/tags/{tagId}", createdTaskId, createdTagId)
				.then()
				.statusCode(204);
	}

	@Test
	@Order(22)
	void removeTagFromTask_notAssigned_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}/tags/{tagId}", createdTaskId, createdTagId)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(23)
	void deleteTask_shouldReturn204() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", createdTaskId)
				.then()
				.statusCode(204);
	}

	@Test
	@Order(24)
	void deleteTask_nonExistent_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(25)
	void cleanup() {
		// Delete tag
		given()
				.when()
				.delete(TAG_PATH + "/{id}", createdTagId)
				.then()
				.statusCode(204);

		// Delete project
		given()
				.when()
				.delete(PROJECT_PATH + "/{id}", createdProjectId)
				.then()
				.statusCode(204);

		// Delete user
		UserControllerIT.deleteUserFromId(createdUserId);
	}
}
