package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

@QuarkusTest
public class UserControllerIT extends HypermediaTestBase {

	// ---------- TESTS ----------

	@Test
	void userJourney_createReadUpdateDelete_viaHypermedia() {
		Response api = apiRoot();
		Response users = openCollection(api, "users");

		assertLink(users, "create", "POST", "create", "create-user");
		String createHref = href(linkByRelAliases(users, "create", "create", "create-user"));

		Response created = POST(createHref, Map.of(
				"username", "hypermedia_user",
				"email", "hypermedia_user@example.com",
				"password", "password123"
		));
		created.then().statusCode(201);

		assertLink(created, "self", "GET", "self");
		assertLink(created, "update", "PUT", "update");
		assertLink(created, "delete", "DELETE", "delete");
		assertLink(created, "collection", "GET", "collection");

		String selfHref = href(linkByRelAliases(created, "self", "self"));
		String updateHref = href(linkByRelAliases(created, "update", "update"));
		String deleteHref = href(linkByRelAliases(created, "delete", "delete"));

		Response fetched = GET(selfHref);
		fetched.then().statusCode(200)
				.body("data.username", equalTo("hypermedia_user"))
				.body("data.email", equalTo("hypermedia_user@example.com"));

		Response updated = PUT(updateHref, Map.of(
				"username", "hypermedia_user_updated",
				"email", "updated@example.com"
		));
		updated.then().statusCode(200)
				.body("data.username", equalTo("hypermedia_user_updated"))
				.body("data.email", equalTo("updated@example.com"));

		DELETE(deleteHref).then().statusCode(204);
		GET(selfHref).then().statusCode(404);
	}

	@Test
	void userValidation_duplicateUsernameInvalidEmailShortPassword_returns400or409() {
		Response api = apiRoot();
		Response users = openCollection(api, "users");
		String createHref = href(linkByRelAliases(users, "create", "create", "create-user"));

		Response user1 = POST(createHref, Map.of(
				"username", "duplicate_user",
				"email", "duplicate@example.com",
				"password", "password123"
		));
		user1.then().statusCode(201);
		String deleteHref = href(linkByRelAliases(user1, "delete", "delete"));

		Response duplicate = POST(createHref, Map.of(
				"username", "duplicate_user",
				"email", "different@example.com",
				"password", "password123"
		));
		duplicate.then().statusCode(409);

		Response invalidEmail = POST(createHref, Map.of(
				"username", "newuser",
				"email", "invalid-email",
				"password", "password123"
		));
		invalidEmail.then().statusCode(400);

		Response shortPassword = POST(createHref, Map.of(
				"username", "newuser2",
				"email", "newuser2@example.com",
				"password", "short"
		));
		shortPassword.then().statusCode(400);

		Response blankUsername = POST(createHref, Map.of(
				"username", "",
				"email", "blank@example.com",
				"password", "password123"
		));
		blankUsername.then().statusCode(400);

		DELETE(deleteHref).then().statusCode(204);
	}

	@Test
	void userCollection_paginationAndFilter_viaHypermedia() {
		Response api = apiRoot();
		Response users = openCollection(api, "users");
		String createHref = href(linkByRelAliases(users, "create", "create", "create-user"));

		Response user1 = POST(createHref, Map.of(
				"username", "filter_test_user1",
				"email", "filter1@example.com",
				"password", "password123"
		));
		user1.then().statusCode(201);

		Response user2 = POST(createHref, Map.of(
				"username", "filter_test_user2",
				"email", "filter2@example.com",
				"password", "password123"
		));
		user2.then().statusCode(201);

		String user1DeleteHref = href(linkByRelAliases(user1, "delete", "delete"));
		String user2DeleteHref = href(linkByRelAliases(user2, "delete", "delete"));

		String selfHref = href(linkByRelAliases(users, "self", "self"));

		Response allUsers = GET(selfHref);
		allUsers.then().statusCode(200)
				.body("content", notNullValue())
				.body("content.size()", greaterThanOrEqualTo(2));

		Response filtered = GET(selfHref + "?filter=filter_test");
		filtered.then().statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(2));

		Response paginated = GET(selfHref + "?page=0&size=1");
		paginated.then().statusCode(200)
				.body("page", equalTo(0))
				.body("size", equalTo(1))
				.body("content.size()", equalTo(1));

		DELETE(user1DeleteHref).then().statusCode(204);
		DELETE(user2DeleteHref).then().statusCode(204);
	}

	@Test
	void userNotFound_returns404() {
		Response notFound = GET("/api/users/999999");
		notFound.then().statusCode(404);

		Response updateNotFound = PUT("/api/users/999999", Map.of(
				"username", "notfound",
				"email", "notfound@example.com"
		));
		updateNotFound.then().statusCode(404);

		Response deleteNotFound = DELETE("/api/users/999999");
		deleteNotFound.then().statusCode(404);
	}
}
