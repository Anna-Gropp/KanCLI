package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import de.thws.kancli.adapters.in.api.dto.CreateUserRequest;
import de.thws.kancli.adapters.in.api.dto.UpdateUserRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.ArrayList;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerIT {

	private static final String BASE_PATH = APIPath.Path.BASE + APIPath.Path.USER;
	private static ArrayList<Integer> UserIds = new ArrayList<>();

	@Test
	@Order(1)
	void createUser_shouldReturn201WithLocationAndHATEOASLinks() {
		CreateUserRequest request = new CreateUserRequest(
				"testuser",
				"testuser@example.com",
				"password123"
		);

		String location = given()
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
				.body("links.find { it.rel == 'collection' }.method", equalTo("GET"))
				.extract()
				.header("Location");

		UserIds.add(Integer.parseInt(location.substring(location.lastIndexOf("/") + 1)));
	}

	@Test
	@Order(2)
	void createUser_withDuplicateUsername_shouldReturn409() {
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
	@Order(3)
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
	@Order(4)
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
	@Order(5)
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
	@Order(6)
	void listUsers_shouldReturnPaginatedResponseWithLinks() {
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
	@Order(7)
	void listUsers_withFilter_shouldReturnFilteredResults() {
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
	@Order(8)
	void listUsers_withPagination_shouldReturnCorrectPage() {
		CreateUserRequest request = new CreateUserRequest(
				"seconduser",
				"second@example.com",
				"password123"
		);

		String location = given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.extract()
				.header("Location");

		UserIds.add(Integer.parseInt(location.substring(location.lastIndexOf("/") + 1)));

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
				.body("links.find { it.rel == 'next' }", notNullValue())
		;
	}

	@Test
	@Order(9)
	void getUserById_shouldReturnUserWithHATEOASLinks() {
		var user_id = UserIds.getFirst();
		given()
				.when()
				.get(BASE_PATH + "/{id}", user_id)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(user_id))
				.body("data.username", equalTo("testuser"))
				.body("data.email", equalTo("testuser@example.com"))
				.body("data.createdAt", notNullValue())
				.body("links.size()", equalTo(4))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/users/" + user_id))
				.body("links.find { it.rel == 'update' }.href", containsString("/api/users/" + user_id))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/users/" + user_id))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/users"));
	}

	@Test
	@Order(10)
	void getUserById_withNonExistentId_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(11)
	void updateUser_shouldReturnUpdatedUser() {
		UpdateUserRequest request = new UpdateUserRequest(
				"updateduser",
				"updated@example.com",
				null
		);

		var user_id = UserIds.getFirst();
		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", user_id)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(user_id))
				.body("data.username", equalTo("updateduser"))
				.body("data.email", equalTo("updated@example.com"))
				.body("links.size()", equalTo(4));
	}

	@Test
	@Order(12)
	void updateUser_withInvalidEmail_shouldReturn400() {
		UpdateUserRequest request = new UpdateUserRequest(
				"updateduser",
				"invalid-email",
				null
		);

		given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.put(BASE_PATH + "/{id}", UserIds.getFirst())
				.then()
				.statusCode(400);
	}

	@Test
	@Order(13)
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
	@Order(14)
	void deleteUser_shouldReturn204() {
		for (int i: UserIds) {
			deleteUserFromId(i);
		}
	}

	public static void deleteUserFromId(long id) {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(204);
	}

	@Test
	@Order(15)
	void deleteUser_alreadyDeleted_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", UserIds.getFirst())
				.then()
				.statusCode(404);
	}

	@Test
	@Order(16)
	void deleteUser_withNonExistentId_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}
}
