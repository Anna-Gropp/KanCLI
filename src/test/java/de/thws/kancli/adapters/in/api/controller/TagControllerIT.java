package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import de.thws.kancli.adapters.in.api.dto.CreateTagRequest;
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
public class TagControllerIT {

	private static final String BASE_PATH = APIPath.Path.BASE + APIPath.Path.TAG;
	private static final ArrayList<Integer> tagIds = new ArrayList<>();

	public static void deleteTagFromId(long id) {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", id)
				.then()
				.statusCode(204);
	}

	@Test
	@Order(1)
	void createTag_shouldReturn201WithLocationAndHATEOASLinks() {
		CreateTagRequest request = new CreateTagRequest("testtag");

		String location = given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.header("Location", notNullValue())
				.body("data.name", equalTo("testtag"))
				.body("data.id", notNullValue())
				.body("links.size()", equalTo(3))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tags/"))
				.body("links.find { it.rel == 'self' }.method", equalTo("GET"))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/tags/"))
				.body("links.find { it.rel == 'delete' }.method", equalTo("DELETE"))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/tags"))
				.body("links.find { it.rel == 'collection' }.method", equalTo("GET"))
				.extract()
				.header("Location");

		tagIds.add(Integer.parseInt(location.substring(location.lastIndexOf("/") + 1)));
	}

	@Test
	@Order(2)
	void createTag_withDuplicateName_shouldReturn409() {
		CreateTagRequest request = new CreateTagRequest("testtag");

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
	void createTag_withBlankName_shouldReturn400() {
		CreateTagRequest request = new CreateTagRequest("");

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
	void createTag_withNameTooLong_shouldReturn400() {
		String longName = "a".repeat(51);
		CreateTagRequest request = new CreateTagRequest(longName);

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
	void listTags_shouldReturnPaginatedResponseWithLinks() {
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
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tags"))
				.body("links.find { it.rel == 'first' }.href", containsString("/api/tags"))
				.body("links.find { it.rel == 'create' }.href", containsString("/api/tags"))
				.body("links.find { it.rel == 'create' }.method", equalTo("POST"));
	}

	@Test
	@Order(6)
	void listTags_withFilter_shouldReturnFilteredResults() {
		given()
				.queryParam("filter", "testtag")
				.when()
				.get(BASE_PATH)
				.then()
				.statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1))
				.body("content[0].name", containsString("testtag"));
	}

	@Test
	@Order(7)
	void listTags_withPagination_shouldReturnCorrectPage() {
		CreateTagRequest request = new CreateTagRequest("secondtag");

		String location = given()
				.contentType(ContentType.JSON)
				.body(request)
				.when()
				.post(BASE_PATH)
				.then()
				.statusCode(201)
				.extract()
				.header("Location");

		tagIds.add(Integer.parseInt(location.substring(location.lastIndexOf("/") + 1)));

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
	@Order(8)
	void getTagById_shouldReturnTagWithHATEOASLinks() {
		var tagId = tagIds.getFirst();
		given()
				.when()
				.get(BASE_PATH + "/{id}", tagId)
				.then()
				.statusCode(200)
				.body("data.id", equalTo(tagId))
				.body("data.name", equalTo("testtag"))
				.body("links.size()", equalTo(3))
				.body("links.find { it.rel == 'self' }.href", containsString("/api/tags/" + tagId))
				.body("links.find { it.rel == 'delete' }.href", containsString("/api/tags/" + tagId))
				.body("links.find { it.rel == 'collection' }.href", containsString("/api/tags"));
	}

	@Test
	@Order(9)
	void getTagById_withNonExistentId_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}

	@Test
	@Order(10)
	void deleteTag_shouldReturn204() {
		for (int id : tagIds) {
			deleteTagFromId(id);
		}
	}

	@Test
	@Order(11)
	void deleteTag_alreadyDeleted_shouldReturn404() {
		given()
				.when()
				.get(BASE_PATH + "/{id}", tagIds.getFirst())
				.then()
				.statusCode(404);
	}

	@Test
	@Order(12)
	void deleteTag_withNonExistentId_shouldReturn404() {
		given()
				.when()
				.delete(BASE_PATH + "/{id}", 999999)
				.then()
				.statusCode(404)
				.body("error", notNullValue());
	}
}
