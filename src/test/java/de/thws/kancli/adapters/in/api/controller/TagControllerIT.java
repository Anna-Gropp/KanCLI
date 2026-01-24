package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

@QuarkusTest
public class TagControllerIT extends HypermediaTestBase {

	// ---------- TESTS ----------

	@Test
	void tagJourney_createReadDelete_viaHypermedia() {
		Response api = apiRoot();
		Response tags = openCollection(api, "tags");

		assertLink(tags, "create", "POST", "create", "create-tag");
		String createHref = href(linkByRelAliases(tags, "create", "create", "create-tag"));

		Response created = POST(createHref, Map.of("name", "hypermedia-tag"));
		created.then().statusCode(201);

		assertLink(created, "self", "GET", "self");
		assertLink(created, "delete", "DELETE", "delete");
		assertLink(created, "collection", "GET", "collection");

		String selfHref = href(linkByRelAliases(created, "self", "self"));
		String deleteHref = href(linkByRelAliases(created, "delete", "delete"));

		Response fetched = GET(selfHref);
		fetched.then().statusCode(200)
				.body("data.name", equalTo("hypermedia-tag"));

		DELETE(deleteHref).then().statusCode(204);
		GET(selfHref).then().statusCode(404);
	}

	@Test
	void tagValidation_duplicateNameBlankNameTooLong_returnsErrors() {
		Response api = apiRoot();
		Response tags = openCollection(api, "tags");
		String createHref = href(linkByRelAliases(tags, "create", "create", "create-tag"));

		Response tag1 = POST(createHref, Map.of("name", "duplicate-tag"));
		tag1.then().statusCode(201);
		String deleteHref = href(linkByRelAliases(tag1, "delete", "delete"));

		Response duplicate = POST(createHref, Map.of("name", "duplicate-tag"));
		duplicate.then().statusCode(409);

		Response blank = POST(createHref, Map.of("name", ""));
		blank.then().statusCode(400);

		String longName = "a".repeat(51);
		Response tooLong = POST(createHref, Map.of("name", longName));
		tooLong.then().statusCode(400);

		DELETE(deleteHref).then().statusCode(204);
	}

	@Test
	void tagCollection_paginationAndFilter_viaHypermedia() {
		Response api = apiRoot();
		Response tags = openCollection(api, "tags");
		String createHref = href(linkByRelAliases(tags, "create", "create", "create-tag"));

		Response tag1 = POST(createHref, Map.of("name", "filter-tag-1"));
		tag1.then().statusCode(201);

		Response tag2 = POST(createHref, Map.of("name", "filter-tag-2"));
		tag2.then().statusCode(201);

		String tag1DeleteHref = href(linkByRelAliases(tag1, "delete", "delete"));
		String tag2DeleteHref = href(linkByRelAliases(tag2, "delete", "delete"));

		String selfHref = href(linkByRelAliases(tags, "self", "self"));

		Response allTags = GET(selfHref);
		allTags.then().statusCode(200)
				.body("content", notNullValue())
				.body("content.size()", greaterThanOrEqualTo(2));

		Response filtered = GET(selfHref + "?filter=filter-tag");
		filtered.then().statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(2));

		Response paginated = GET(selfHref + "?page=0&size=1");
		paginated.then().statusCode(200)
				.body("page", equalTo(0))
				.body("size", equalTo(1))
				.body("content.size()", equalTo(1));

		DELETE(tag1DeleteHref).then().statusCode(204);
		DELETE(tag2DeleteHref).then().statusCode(204);
	}

	@Test
	void tagNotFound_returns404() {
		Response notFound = GET("/api/tags/999999");
		notFound.then().statusCode(404);

		Response deleteNotFound = DELETE("/api/tags/999999");
		deleteNotFound.then().statusCode(404);
	}
}
