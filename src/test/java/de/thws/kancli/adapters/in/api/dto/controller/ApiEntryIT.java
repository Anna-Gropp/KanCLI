package de.thws.kancli.adapters.in.api.dto.controller;

import de.thws.kancli.adapters.in.api.controller.HypermediaTestBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ApiEntryIT extends HypermediaTestBase {

	// ---------- TESTS ----------

	@Test
	void apiRoot_providesHypermediaLinks_toAllCollections() {
		Response api = apiRoot();
		api.then().statusCode(200);

		assertLink(api, "users", "GET", "users");
		assertLink(api, "projects", "GET", "projects");
		assertLink(api, "tasks", "GET", "tasks");
		assertLink(api, "tags", "GET", "tags");
	}

	@Test
	void invalidEntryPoint_returns404() {
		Response invalid = GET("/ApI");
		invalid.then().statusCode(404);
	}
}
