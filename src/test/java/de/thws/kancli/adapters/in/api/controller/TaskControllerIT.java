package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;

@QuarkusTest
public class TaskControllerIT extends HypermediaTestBase {

	// ---------- TESTS ----------

	@Test
	void taskJourney_createReadUpdateDelete_viaHypermedia() {
		Map<String, String> fixtures = createTaskFixtures();

		Response api = apiRoot();
		Response tasks = openCollection(api, "tasks");

		assertLink(tasks, "create", "POST", "create", "create-task");
		String createHref = href(linkByRelAliases(tasks, "create", "create", "create-task"));

		Response created = POST(createHref, Map.of(
				"title", "Hypermedia Task",
				"description", "Task via hypermedia",
				"category", "FEATURE",
				"projectId", fixtures.get("projectId"),
				"assignedUserId", fixtures.get("userId")
		));
		created.then().statusCode(201);

		assertLink(created, "self", "GET", "self");
		assertLink(created, "update", "PUT", "update");
		assertLink(created, "delete", "DELETE", "delete");
		assertLink(created, "update-state", "PATCH", "update-state");
		assertLink(created, "tags", "GET", "tags");
		assertLink(created, "add-tag", "POST", "add-tag");
		assertLink(created, "project", "GET", "project");

		String selfHref = href(linkByRelAliases(created, "self", "self"));
		String updateHref = href(linkByRelAliases(created, "update", "update"));
		String deleteHref = href(linkByRelAliases(created, "delete", "delete"));

		Response fetched = GET(selfHref);
		fetched.then().statusCode(200)
				.body("data.title", equalTo("Hypermedia Task"))
				.body("data.description", equalTo("Task via hypermedia"));

		Response updated = PUT(updateHref, Map.of(
				"title", "Updated Hypermedia Task",
				"description", "Updated description",
				"category", "BUG"
		));
		updated.then().statusCode(200)
				.body("data.title", equalTo("Updated Hypermedia Task"))
				.body("data.category", equalTo("BUG"));

		DELETE(deleteHref).then().statusCode(204);
		GET(selfHref).then().statusCode(404);

		cleanupFixtures(fixtures);
	}

	@Test
	void taskJourney_stateTransitions_viaHypermedia() {
		Map<String, String> fixtures = createTaskFixtures();

		Response api = apiRoot();
		Response tasks = openCollection(api, "tasks");
		String createHref = href(linkByRelAliases(tasks, "create", "create", "create-task"));

		Response created = POST(createHref, Map.of(
				"title", "State Transition Task",
				"description", "Test state transitions",
				"category", "FEATURE",
				"projectId", fixtures.get("projectId"),
				"assignedUserId", fixtures.get("userId")
		));
		created.then().statusCode(201)
				.body("data.state", equalTo("TODO"));

		assertLink(created, "update-state", "PATCH", "update-state");
		String updateStateHref = href(linkByRelAliases(created, "update-state", "update-state"));
		String deleteHref = href(linkByRelAliases(created, "delete", "delete"));

		Response inProgress = PATCH(updateStateHref, Map.of("state", "IN_PROGRESS"));
		inProgress.then().statusCode(200)
				.body("data.state", equalTo("IN_PROGRESS"));

		Response done = PATCH(updateStateHref, Map.of("state", "DONE"));
		done.then().statusCode(200)
				.body("data.state", equalTo("DONE"));

		Response invalidState = PATCH(updateStateHref, Map.of("state", "INVALID_STATE"));
		invalidState.then().statusCode(400);

		DELETE(deleteHref).then().statusCode(204);
		cleanupFixtures(fixtures);
	}

	@Test
	void taskJourney_tagManagement_viaHypermedia() {
		Map<String, String> fixtures = createTaskFixtures();

		Response api = apiRoot();
		Response tasks = openCollection(api, "tasks");
		Response tags = openCollection(api, "tags");

		String createTaskHref = href(linkByRelAliases(tasks, "create", "create", "create-task"));
		String createTagHref = href(linkByRelAliases(tags, "create", "create", "create-tag"));

		Response tag = POST(createTagHref, Map.of("name", "task-tag"));
		tag.then().statusCode(201);
		Long tagId = idFromData(tag);
		String tagDeleteHref = href(linkByRelAliases(tag, "delete", "delete"));

		Response task = POST(createTaskHref, Map.of(
				"title", "Tag Management Task",
				"description", "Test tag management",
				"category", "FEATURE",
				"projectId", fixtures.get("projectId"),
				"assignedUserId", fixtures.get("userId")
		));
		task.then().statusCode(201);
		String taskDeleteHref = href(linkByRelAliases(task, "delete", "delete"));

		assertLink(task, "tags", "GET", "tags");
		assertLink(task, "add-tag", "POST", "add-tag");

		String tagsHref = href(linkByRelAliases(task, "tags", "tags"));
		String addTagHref = href(linkByRelAliases(task, "add-tag", "add-tag"));

		Response taskTags = GET(tagsHref);
		taskTags.then().statusCode(200)
				.body("data.size()", equalTo(0));

		assertLink(taskTags, "add-tag", "POST", "add-tag");

		Response addedTag = POST(addTagHref, Map.of("tagId", tagId));
		addedTag.then().statusCode(201);

		assertLink(addedTag, "remove", "DELETE", "remove");
		String removeHref = href(linkByRelAliases(addedTag, "remove", "remove"));

		Response tagsAfterAdd = GET(tagsHref);
		tagsAfterAdd.then().statusCode(200)
				.body("data.size()", equalTo(1));

		Response duplicateTag = POST(addTagHref, Map.of("tagId", tagId));
		duplicateTag.then().statusCode(409);

		DELETE(removeHref).then().statusCode(204);

		Response tagsAfterRemove = GET(tagsHref);
		tagsAfterRemove.then().statusCode(200)
				.body("data.size()", equalTo(0));

		DELETE(taskDeleteHref).then().statusCode(204);
		DELETE(tagDeleteHref).then().statusCode(204);
		cleanupFixtures(fixtures);
	}

	@Test
	void taskValidation_invalidInputs_returnsErrors() {
		Map<String, String> fixtures = createTaskFixtures();

		Response api = apiRoot();
		Response tasks = openCollection(api, "tasks");
		String createHref = href(linkByRelAliases(tasks, "create", "create", "create-task"));

		Response invalidProject = POST(createHref, Map.of(
				"title", "Invalid Project Task",
				"description", "Description",
				"category", "FEATURE",
				"projectId", 999999L,
				"assignedUserId", fixtures.get("userId")
		));
		invalidProject.then().statusCode(404);

		Response invalidCategory = POST(createHref, Map.of(
				"title", "Invalid Category Task",
				"description", "Description",
				"category", "INVALID_CATEGORY",
				"projectId", fixtures.get("projectId")
		));
		invalidCategory.then().statusCode(400);

		cleanupFixtures(fixtures);
	}

	@Test
	void taskCollection_filtersAndPagination_viaHypermedia() {
		Map<String, String> fixtures = createTaskFixtures();

		Response api = apiRoot();
		Response tasks = openCollection(api, "tasks");
		String createHref = href(linkByRelAliases(tasks, "create", "create", "create-task"));

		Response task1 = POST(createHref, Map.of(
				"title", "Filter Task 1",
				"description", "First task",
				"category", "FEATURE",
				"projectId", fixtures.get("projectId"),
				"assignedUserId", fixtures.get("userId")
		));
		task1.then().statusCode(201);

		Response task2 = POST(createHref, Map.of(
				"title", "Filter Task 2",
				"description", "Second task",
				"category", "BUG",
				"projectId", fixtures.get("projectId"),
				"assignedUserId", fixtures.get("userId")
		));
		task2.then().statusCode(201);

		String task1DeleteHref = href(linkByRelAliases(task1, "delete", "delete"));
		String task2DeleteHref = href(linkByRelAliases(task2, "delete", "delete"));

		String selfHref = href(linkByRelAliases(tasks, "self", "self"));

		Response allTasks = GET(selfHref);
		allTasks.then().statusCode(200)
				.body("content", notNullValue())
				.body("content.size()", greaterThanOrEqualTo(2));

		Response filteredByState = GET(selfHref + "?state=TODO");
		filteredByState.then().statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(2));

		Response filteredByCategory = GET(selfHref + "?category=FEATURE");
		filteredByCategory.then().statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(1));

		Response filteredByProject = GET(selfHref + "?projectId=" + fixtures.get("projectId"));
		filteredByProject.then().statusCode(200)
				.body("content.size()", greaterThanOrEqualTo(2));

		Response paginated = GET(selfHref + "?page=0&size=1");
		paginated.then().statusCode(200)
				.body("page", equalTo(0))
				.body("size", equalTo(1))
				.body("content.size()", equalTo(1));

		Response invalidState = GET(selfHref + "?state=INVALID_STATE");
		invalidState.then().statusCode(400);

		DELETE(task1DeleteHref).then().statusCode(204);
		DELETE(task2DeleteHref).then().statusCode(204);
		cleanupFixtures(fixtures);
	}

	@Test
	void taskNotFound_returns404() {
		Response notFound = GET("/api/tasks/999999");
		notFound.then().statusCode(404);

		Response updateNotFound = PUT("/api/tasks/999999", Map.of(
				"title", "Not Found",
				"description", "Does not exist",
				"category", "FEATURE"
		));
		updateNotFound.then().statusCode(404);

		Response deleteNotFound = DELETE("/api/tasks/999999");
		deleteNotFound.then().statusCode(404);
	}

	// ---------- HELPER ----------

	private Map<String, String> createTaskFixtures() {
		Response api = apiRoot();
		Response projects = openCollection(api, "projects");
		Response users = openCollection(api, "users");

		String createProjectHref = href(linkByRelAliases(projects, "create", "create", "create-project"));
		String createUserHref = href(linkByRelAliases(users, "create", "create", "create-user"));

		Response project = POST(createProjectHref, Map.of(
				"name", "Task Test Project " + System.currentTimeMillis(),
				"description", "Project for task tests",
				"initialUserIds", List.of()
		));
		project.then().statusCode(201);
		String projectId = idFromData(project).toString();
		String projectDeleteHref = href(linkByRelAliases(project, "delete", "delete"));

		Response user = POST(createUserHref, Map.of(
				"username", "task_user_" + System.currentTimeMillis(),
				"email", "task_user_" + System.currentTimeMillis() + "@example.com",
				"password", "password123"
		));
		user.then().statusCode(201);
		String userId = idFromData(user).toString();
		String userDeleteHref = href(linkByRelAliases(user, "delete", "delete"));

		return Map.of(
				"projectId", projectId,
				"userId", userId,
				"projectDeleteHref", projectDeleteHref,
				"userDeleteHref", userDeleteHref
		);
	}

	private void cleanupFixtures(Map<String, String> fixtures) {
		DELETE(fixtures.get("projectDeleteHref")).then().statusCode(204);
		DELETE(fixtures.get("userDeleteHref")).then().statusCode(204);
	}
}
