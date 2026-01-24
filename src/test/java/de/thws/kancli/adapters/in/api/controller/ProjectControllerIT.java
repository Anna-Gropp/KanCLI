package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;

@QuarkusTest
public class ProjectControllerIT extends HypermediaTestBase {

	// ---------- TESTS ----------

	@Test
	void projectJourney_createReadUpdateDelete_viaHypermedia() {
		Response api = apiRoot();
		Response projects = openCollection(api, "projects");

		assertLink(projects, "create", "POST", "create", "create-project");
		String createHref = href(linkByRelAliases(projects, "create", "create", "create-project"));

		Response created = POST(createHref, Map.of(
				"name", "Hypermedia Project",
				"description", "Test project via hypermedia",
				"initialUserIds", List.of()
		));
		created.then().statusCode(201);

		assertLink(created, "self", "GET", "self");
		assertLink(created, "update", "PUT", "update");
		assertLink(created, "delete", "DELETE", "delete");
		assertLink(created, "collection", "GET", "collection");
		assertLink(created, "users", "GET", "users");

		String selfHref = href(linkByRelAliases(created, "self", "self"));
		String updateHref = href(linkByRelAliases(created, "update", "update"));
		String deleteHref = href(linkByRelAliases(created, "delete", "delete"));

		Response fetched = GET(selfHref);
		fetched.then().statusCode(200)
				.body("data.name", equalTo("Hypermedia Project"))
				.body("data.description", equalTo("Test project via hypermedia"));

		Response updated = PUT(updateHref, Map.of(
				"name", "Updated Hypermedia Project",
				"description", "Updated description"
		));
		updated.then().statusCode(200)
				.body("data.name", equalTo("Updated Hypermedia Project"))
				.body("data.description", equalTo("Updated description"));

		DELETE(deleteHref).then().statusCode(204);
		GET(selfHref).then().statusCode(404);
	}

	@Test
	void projectJourney_addAndRemoveUsers_viaHypermedia() {
		Response api = apiRoot();
		Response projects = openCollection(api, "projects");
		Response users = openCollection(api, "users");

		String createProjectHref = href(linkByRelAliases(projects, "create", "create", "create-project"));
		String createUserHref = href(linkByRelAliases(users, "create", "create", "create-user"));

		Response user = POST(createUserHref, Map.of(
				"username", "project_user",
				"email", "project_user@example.com",
				"password", "password123"
		));
		user.then().statusCode(201);
		Long userId = idFromData(user);
		String userDeleteHref = href(linkByRelAliases(user, "delete", "delete"));

		Response project = POST(createProjectHref, Map.of(
				"name", "User Management Project",
				"description", "Test project user management",
				"initialUserIds", List.of()
		));
		project.then().statusCode(201);
		String projectDeleteHref = href(linkByRelAliases(project, "delete", "delete"));

		assertLink(project, "users", "GET", "users");
		String projectUsersHref = href(linkByRelAliases(project, "users", "users"));

		Response projectUsers = GET(projectUsersHref);
		projectUsers.then().statusCode(200)
				.body("data.size()", equalTo(0));

		assertLink(projectUsers, "add-user", "POST", "add-user");
		String addUserHref = href(linkByRelAliases(projectUsers, "add-user", "add-user"));

		Response addedUser = POST(addUserHref, Map.of("userId", userId));
		addedUser.then().statusCode(201);

		assertLink(addedUser, "remove", "DELETE", "remove");
		String removeHref = href(linkByRelAliases(addedUser, "remove", "remove"));

		Response usersAfterAdd = GET(projectUsersHref);
		usersAfterAdd.then().statusCode(200)
				.body("data.size()", equalTo(1));

		DELETE(removeHref).then().statusCode(204);

		Response usersAfterRemove = GET(projectUsersHref);
		usersAfterRemove.then().statusCode(200)
				.body("data.size()", equalTo(0));

		DELETE(projectDeleteHref).then().statusCode(204);
		DELETE(userDeleteHref).then().statusCode(204);
	}

	@Test
	void projectValidation_duplicateNameBlankName_returnsErrors() {
		Response api = apiRoot();
		Response projects = openCollection(api, "projects");
		String createHref = href(linkByRelAliases(projects, "create", "create", "create-project"));

		Response project1 = POST(createHref, Map.of(
				"name", "Duplicate Project",
				"description", "Original project",
				"initialUserIds", List.of()
		));
		project1.then().statusCode(201);
		String deleteHref = href(linkByRelAliases(project1, "delete", "delete"));

		Response duplicate = POST(createHref, Map.of(
				"name", "Duplicate Project",
				"description", "Different description",
				"initialUserIds", List.of()
		));
		duplicate.then().statusCode(409);

		Response blank = POST(createHref, Map.of(
				"name", "",
				"description", "Blank name project",
				"initialUserIds", List.of()
		));
		blank.then().statusCode(400);

		DELETE(deleteHref).then().statusCode(204);
	}

	@Test
	void projectCollection_paginationAndFilter_viaHypermedia() {
		Response api = apiRoot();
		Response projects = openCollection(api, "projects");
		String createHref = href(linkByRelAliases(projects, "create", "create", "create-project"));

		Response proj1 = POST(createHref, Map.of(
				"name", "Filter Project 1",
				"description", "First filter test",
				"initialUserIds", List.of()
		));
		proj1.then().statusCode(201);

		Response proj2 = POST(createHref, Map.of(
				"name", "Filter Project 2",
				"description", "Second filter test",
				"initialUserIds", List.of()
		));
		proj2.then().statusCode(201);

		String proj1DeleteHref = href(linkByRelAliases(proj1, "delete", "delete"));
		String proj2DeleteHref = href(linkByRelAliases(proj2, "delete", "delete"));

		String selfHref = href(linkByRelAliases(projects, "self", "self"));

		Response allProjects = GET(selfHref);
		allProjects.then().statusCode(200)
				.body("content", notNullValue())
				.body("content.size()", greaterThanOrEqualTo(2));

		Response filtered = GET(selfHref + "?filter=Filter Project");
		filtered.then().statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(2));

		Response paginated = GET(selfHref + "?page=0&size=1");
		paginated.then().statusCode(200)
				.body("page", equalTo(0))
				.body("size", equalTo(1))
				.body("content.size()", equalTo(1));

		DELETE(proj1DeleteHref).then().statusCode(204);
		DELETE(proj2DeleteHref).then().statusCode(204);
	}

	@Test
	void projectNotFound_returns404() {
		Response notFound = GET("/api/projects/999999");
		notFound.then().statusCode(404);

		Response updateNotFound = PUT("/api/projects/999999", Map.of(
				"name", "Not Found",
				"description", "Does not exist"
		));
		updateNotFound.then().statusCode(404);

		Response deleteNotFound = DELETE("/api/projects/999999");
		deleteNotFound.then().statusCode(404);
	}
}
