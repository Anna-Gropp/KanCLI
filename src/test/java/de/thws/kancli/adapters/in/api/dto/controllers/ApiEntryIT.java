package de.thws.kancli.adapters.in.api.dto.controllers;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;

// https://github.com/rest-assured/rest-assured/wiki/GettingStarted
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class ApiEntryIT {

	@Test
	void entryPointReturnsLinks() {
		given()
				.when().get(APIPath.BASE.path())
				.then()
				.statusCode(200)
				.body("links.size()", greaterThan(0))
				.body("links.find { it.rel == 'users' }.href", containsString("/api/users"))
				.body("links.find { it.rel == 'projects' }.href", containsString("/api/projects"))
				.body("links.find { it.rel == 'tasks' }.href", containsString("/api/tasks"))
				.body("links.find { it.rel == 'tags' }.href", containsString("/api/tags"));
	}

	@Test
	void invalidEntryPoint() {
		given().when().get("ApI").then().statusCode(404);
	}
}
