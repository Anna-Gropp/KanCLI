package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import de.thws.kancli.adapters.in.api.dto.AddUserToProjectRequest;
import de.thws.kancli.adapters.in.api.dto.CreateProjectRequest;
import de.thws.kancli.adapters.in.api.dto.CreateUserRequest;
import de.thws.kancli.adapters.in.api.dto.UpdateProjectRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProjectControllerIT {

	private static final String BASE_PATH = APIPath.Path.BASE + APIPath.Path.PROJECT;
	private static final String USER_PATH = APIPath.Path.BASE + APIPath.Path.USER;
	private static Long createdProjectId;
	private static Long createdUserId;

	@Test
	@Order(1)
	void createProject_shouldReturn201WithLocationAndLinks() {
		CreateProjectRequest request = new CreateProjectRequest(
				"Test Project",
				"A test project description",
				null
		);

		String location = given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("data.name", equalTo("Test Project"))
				.body("data.description", equalTo("A test project description"))
				.body("data.id", notNullValue())
				.body("links.size()", equalTo(5))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/projects/"))
				.body("links.find { it.rel == 'self' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/projects/"))
				.body("links.find { it.rel == 'update' }.method", equalTo("PUT"))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/projects/"))
				.body("links.find { it.rel == 'delete' }.method", equalTo("DELETE"))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/projects"))
				.body("links.find { it.rel == 'collection' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'users' }.href", containsString("/api/projects/"))
				.body("links.find { it.rel == 'users' }.method", equalTo("GET"))
				.extract()
				.header("Location");

		createdProjectId = Long.parseLong(location.substring(location.lastIndexOf("/") + 1));
	}

	@Test
	@Order(2)
	void createProject_withDuplicateName_shouldReturn409() {
		CreateProjectRequest request = new CreateProjectRequest(
				"Test Project",
				"Different description",
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(409)
				.body("error", notNullValue());
	}

	@Test
	@Order(3)
	void createProject_withBlankName_shouldReturn400() {
		CreateProjectRequest request = new CreateProjectRequest(
				"",
				"Description",
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(400);
	}

	@Test
	@Order(4)
	void listProjects_shouldReturnPaginatedResponse() {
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
				.body("links.find { it.rel == 'self' }.href", containsString("/api/projects"))
				.body("links.find { it.rel == 'first' }.href", containsString("/api/projects"))
				.body("links.find { it.rel == 'create' }.href", containsString("/api/projects"))
				.body("links.find { it.rel == 'create' }.method", equalTo("POST"));
	}

	@Test
	@Order(5)
	void listProjects_withFilter_shouldReturnFilteredResults() {
		given()
				.queryParam("filter", "Test")
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("content[0].name", containsString("Test"));
	}

	@Test
	@Order(6)
	void listProjects_withPagination_shouldReturnCorrectPage() {
		CreateProjectRequest request = new CreateProjectRequest(
				"Second Project",
				"Second project description",
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201);

		given()
				.queryParam("page", 0)
				.queryParam("size", 1)
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("page", equalTo(0))
				.body("size", equalTo(1))
				.body("content.size()", equalTo(1))
				.body("totalElements", greaterThanOrEqualTo(1))
				.body("links.find { it.rel == 'next' }", notNullValue());
	}

	@Test
	@Order(7)
	void getProjectById_shouldReturnProjectWithLinks() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", createdProjectId)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(createdProjectId.intValue()))
				.body("data.name", equalTo("Test Project"))
				.body("data.description", equalTo("A test project description"))
				.body("data.createdAt", notNullValue())
				.body("links.size()", equalTo(5))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/projects/" + createdProjectId))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/projects/" + createdProjectId))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/projects/" + createdProjectId))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/projects"))
				.body("links.find { it.rel == 'users' }.href", containsString("/api/projects/" + createdProjectId + "/users"));
	}

	@Test
	@Order(8)
	void getProjectById_nonExistent_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(9)
	void updateProject_shouldReturnUpdatedProject() {
		UpdateProjectRequest request = new UpdateProjectRequest(
				"Updated Project",
				"Updated description"
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", createdProjectId)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(createdProjectId.intValue()))
				.body("data.name", equalTo("Updated Project"))
				.body("data.description", equalTo("Updated description"))
				.body("links.size()", equalTo(5));
	}

	@Test
	@Order(10)
	void updateProject_nonExistent_shouldReturn404() {
		UpdateProjectRequest request = new UpdateProjectRequest(
				"Updated Project",
				"Updated description"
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
	@Order(11)
	void addUserToProject_shouldReturn201() {
		// First create a user
		CreateUserRequest userRequest = new CreateUserRequest(
				"projectuser",
				"projectuser@example.com",
				"password123"
		);

		String location = given()
				.contentType(ContentType.JSON)
				.body(userRequest)
				.when()
				.post(USER_PATH)
				.then()
				.statusCode(201)
				.extract()
				.header("Location");

		createdUserId = Long.parseLong(location.substring(location.lastIndexOf("/") + 1));

		// Now assign the user to the project
		AddUserToProjectRequest request = new AddUserToProjectRequest(createdUserId);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH + "/{id}/users", createdProjectId)
				.then()
				.statusCode(201)
				.body("data.projectId", equalTo(createdProjectId.intValue()))
				.body("data.userId", equalTo(createdUserId.intValue()))
				.body("links.find { it.rel == 'self' }", notNullValue())
				.body("links.find { it.rel == 'user' }", notNullValue())
				.body("links.find { it.rel == 'project' }", notNullValue());
	}

	@Test
	@Order(12)
	void addUserToProject_userNotFound_shouldReturn404() {
		AddUserToProjectRequest request = new AddUserToProjectRequest(999999L);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH + "/{id}/users", createdProjectId)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(13)
	void addUserToProject_alreadyAssigned_shouldReturn409() {
		AddUserToProjectRequest request = new AddUserToProjectRequest(createdUserId);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH + "/{id}/users", createdProjectId)
				.then()
				.statusCode(409)
				.body("error", notNullValue());
	}

	@Test
	@Order(14)
	void getProjectUsers_shouldReturnUserList() {
		given()
				.when()
				.get(BASE_PATH + "/{id}/users", createdProjectId)
				.then()
				.statusCode(200)
				.body("data", notNullValue())
				.body("data.size()", greaterThanOrEqualTo(1))
				.body("data[0].data.id", notNullValue())
				// .body("data[0].links.find { it.rel == 'self' }", notNullValue())
				.body("data[0].links.find { it.rel == 'remove' }", notNullValue())
				.body("data[0].links.find { it.rel == 'user' }", notNullValue())
				.body("links.find { it.rel == 'self' }.href", containsString("/api/projects/" + createdProjectId + "/users"))
				.body("links.find { it.rel == 'add-user' }.href", containsString("/api/projects/" + createdProjectId + "/users"))
				.body("links.find { it.rel == 'add-user' }.method", equalTo("POST"))
				.body("links.find { it.rel == 'project' }.href", containsString("/api/projects/" + createdProjectId));
	}

	@Test
	@Order(15)
	void removeUserFromProject_shouldReturn204() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}/users/{userId}", createdProjectId, createdUserId)
				.then()
				.statusCode(204);
	}

	@Test
	@Order(16)
	void removeUserFromProject_notAssigned_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}/users/{userId}", createdProjectId, createdUserId)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(17)
	void deleteProject_shouldReturn204() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", createdProjectId)
				.then()
				.statusCode(204);
	}

	@Test
	@Order(18)
	void deleteProject_nonExistent_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(19)
	void cleanup() {
		UserControllerIT.deleteUserFromId(createdUserId);
	}
}
