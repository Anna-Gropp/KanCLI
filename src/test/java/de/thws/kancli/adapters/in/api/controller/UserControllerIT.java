package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import de.thws.kancli.adapters.in.api.dto.CreateUserRequest;
import de.thws.kancli.adapters.in.api.dto.UpdateUserRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class UserControllerIT {

	private static final String BASE_PATH = APIPath.Path.BASE + APIPath.Path.USER;

	@Inject
	EntityManager em;

	public static void deleteUserFromId(long id) {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(204);
	}

	@BeforeEach
	@Transactional
	void cleanupDb() {
		em.createNativeQuery("DELETE FROM users").executeUpdate();
	}

	private Long createUserAndReturnId(String username, String email, String password) {
		CreateUserRequest request = new CreateUserRequest(username, email, password);

		String location = given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.extract()
				.header("Location");

		return Long.parseLong(location.substring(location.lastIndexOf("/") + 1));
	}

	@Test
	void createUser_shouldReturn201WithLocationAndHATEOASLinks() {
		CreateUserRequest request = new CreateUserRequest(
				"testuser",
				"testuser@example.com",
				"password123"
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("data.username", equalTo("testuser"))
				.body("data.email", equalTo("testuser@example.com"))
				.body("data.id", notNullValue())
				.body("links.size()", equalTo(4))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/users/"))
				.body("links.find { it.rel == 'self' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/users/"))
				.body("links.find { it.rel == 'update' }.method", equalTo("PUT"))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/users/"))
				.body("links.find { it.rel == 'delete' }.method", equalTo("DELETE"))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/users"))
				.body("links.find { it.rel == 'collection' }.method", equalTo("GET"));
	}

	@Test
	void createUser_withDuplicateUsername_shouldReturn409() {
		createUserAndReturnId("testuser", "testuser@example.com", "password123");

		CreateUserRequest request = new CreateUserRequest(
				"testuser",
				"different@example.com",
				"password123"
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
	void createUser_withInvalidEmail_shouldReturn400() {
		CreateUserRequest request = new CreateUserRequest(
				"newuser",
				"invalid-email",
				"password123"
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
	void createUser_withShortPassword_shouldReturn400() {
		CreateUserRequest request = new CreateUserRequest(
				"newuser",
				"newuser@example.com",
				"short"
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
	void createUser_withBlankUsername_shouldReturn400() {
		CreateUserRequest request = new CreateUserRequest(
				"",
				"newuser@example.com",
				"password123"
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
	void listUsers_shouldReturnPaginatedResponseWithLinks() {
		createUserAndReturnId("testuser", "testuser@example.com", "password123");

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
				.body("links.find { it.rel == 'self' }.href", containsString("/api/users"))
				.body("links.find { it.rel == 'first' }.href", containsString("/api/users"))
				.body("links.find { it.rel == 'create' }.href", containsString("/api/users"))
				.body("links.find { it.rel == 'create' }.method", equalTo("POST"));
	}

	@Test
	void listUsers_withFilter_shouldReturnFilteredResults() {
		createUserAndReturnId("testuser", "testuser@example.com", "password123");
		createUserAndReturnId("seconduser", "second@example.com", "password123");

		given()
				.queryParam("filter", "testuser")
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("content[0].username", containsString("testuser"));
	}

	@Test
	void listUsers_withPagination_shouldReturnCorrectPage() {
		createUserAndReturnId("firstuser", "first@example.com", "password123");
		createUserAndReturnId("seconduser", "second@example.com", "password123");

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
	void getUserById_shouldReturnUserWithHATEOASLinks() {
		Long id = createUserAndReturnId("testuser", "testuser@example.com", "password123");

		given()
				.when()
				.get(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(id.intValue()))
				.body("data.username", equalTo("testuser"))
				.body("data.email", equalTo("testuser@example.com"))
				.body("data.createdAt", notNullValue())
				.body("links.size()", equalTo(4))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/users/" + id))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/users/" + id))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/users/" + id))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/users"));
	}

	@Test
	void getUserById_withNonExistentId_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	void updateUser_shouldReturnUpdatedUser() {
		Long id = createUserAndReturnId("testuser", "testuser@example.com", "password123");

		UpdateUserRequest request = new UpdateUserRequest(
				"updateduser",
				"updated@example.com",
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(id.intValue()))
				.body("data.username", equalTo("updateduser"))
				.body("data.email", equalTo("updated@example.com"))
				.body("links.size()", equalTo(4));
	}

	@Test
	void updateUser_withInvalidEmail_shouldReturn400() {
		Long id = createUserAndReturnId("testuser", "testuser@example.com", "password123");

		UpdateUserRequest request = new UpdateUserRequest(
				"updateduser",
				"invalid-email",
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(400);
	}

	@Test
	void updateUser_withNonExistentId_shouldReturn404() {
		UpdateUserRequest request = new UpdateUserRequest(
				"updateduser",
				"updated@example.com",
				null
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
	void deleteUser_shouldReturn204() {
		Long id = createUserAndReturnId("testuser", "testuser@example.com", "password123");
		deleteUserFromId(id);
	}

	@Test
	void deleteUser_alreadyDeleted_shouldReturn404() {
		Long id = createUserAndReturnId("testuser", "testuser@example.com", "password123");

		given().when().delete(BASE_PATH + "/{id}", id).then().statusCode(204);

		given()
				.when()
				.get(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(404);
	}

	@Test
	void deleteUser_withNonExistentId_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}
}
