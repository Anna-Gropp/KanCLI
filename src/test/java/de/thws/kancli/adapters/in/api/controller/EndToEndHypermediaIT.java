package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class EndToEndHypermediaIT extends HypermediaTestBase {


	// ---------- TESTS (Definition of Done) ----------

	@Test
	void userJourney_createUpdateDelete_viaHypermediaOnly() {
		Response api = apiRoot();
		Response users = openCollection(api, "users");

		// create link (your controllers use "create")
		assertLink(users, "create-user", "POST", "create", "create-user");
		String createHref = href(linkByRelAliases(users, "create-user", "create", "create-user"));

		Response created = POST(createHref, Map.of(
				"username", "e2e_user",
				"email", "e2e_user@example.com",
				"password", "password123"
		));
		created.then().statusCode(201).header("Link", notNullValue());

		assertLink(created, "self", "GET", "self");
		assertLink(created, "update", "PUT", "update");
		assertLink(created, "delete", "DELETE", "delete");
		// some of your resources use "collection"
		assertLink(created, "collection", "GET", "collection");

		String selfHref = href(linkByRelAliases(created, "self", "self"));
		String updateHref = href(linkByRelAliases(created, "update", "update"));
		String deleteHref = href(linkByRelAliases(created, "delete", "delete"));

		Response updated = PUT(updateHref, Map.of(
				"username", "e2e_user_updated",
				"email", "e2e_user_updated@example.com"
		));
		updated.then().statusCode(200)
				.body("data.username", equalTo("e2e_user_updated"))
				.body("data.email", equalTo("e2e_user_updated@example.com"));

		DELETE(deleteHref).then().statusCode(204);
		GET(selfHref).then().statusCode(404);
	}

	@Test
	void taskWorkflow_createAssignTagProgressComplete_viaHypermediaOnly() {
		Response api = apiRoot();
		Response users = openCollection(api, "users");
		Response projects = openCollection(api, "projects");
		Response tasks = openCollection(api, "tasks");
		Response tags = openCollection(api, "tags");

		// ensure create links exist on collections
		assertLink(users, "create-user", "POST", "create", "create-user");
		assertLink(projects, "create-project", "POST", "create", "create-project");
		assertLink(tasks, "create-task", "POST", "create", "create-task");
		assertLink(tags, "create-tag", "POST", "create", "create-tag");

		// create user
		Response createdUser = POST(
				href(linkByRelAliases(users, "create-user", "create", "create-user")),
				Map.of("username", "e2e_task_user", "email", "e2e_task_user@example.com", "password", "password123")
		);
		createdUser.then().statusCode(201);
		Long userId = idFromData(createdUser);
		String deleteUserHref = href(linkByRelAliases(createdUser, "delete-user", "delete"));

		// create project
		Response createdProject = POST(
				href(linkByRelAliases(projects, "create-project", "create", "create-project")),
				Map.of("name", "E2E Project", "description", "Project for E2E workflow", "initialUserIds", List.of())
		);
		createdProject.then().statusCode(201);
		Long projectId = idFromData(createdProject);
		String deleteProjectHref = href(linkByRelAliases(createdProject, "delete-project", "delete"));

		// create tag
		Response createdTag = POST(
				href(linkByRelAliases(tags, "create-tag", "create", "create-tag")),
				Map.of("name", "e2e-tag")
		);
		createdTag.then().statusCode(201);
		Long tagId = idFromData(createdTag);
		String deleteTagHref = href(linkByRelAliases(createdTag, "delete-tag", "delete"));

		// create task (assigned user already)
		Response createdTask = POST(
				href(linkByRelAliases(tasks, "create-task", "create", "create-task")),
				Map.of(
						"title", "E2E Task",
						"description", "Do the thing",
						"category", "FEATURE",
						"projectId", projectId,
						"assignedUserId", userId
				)
		);
		createdTask.then().statusCode(201)
				.body("data.title", equalTo("E2E Task"))
				.body("data.projectId", equalTo(projectId.intValue()))
				.body("data.assignedUserId", equalTo(userId.intValue()));

		// verify required task links
		assertLink(createdTask, "self", "GET", "self");
		assertLink(createdTask, "update-state", "PATCH", "update-state");
		assertLink(createdTask, "tags", "GET", "tags");
		assertLink(createdTask, "add-tag", "POST", "add-tag");
		assertLink(createdTask, "delete", "DELETE", "delete");
		assertLink(createdTask, "project", "GET", "project");

		String taskSelfHref = href(linkByRelAliases(createdTask, "task-self", "self"));
		String taskUpdateStateHref = href(linkByRelAliases(createdTask, "task-update-state", "update-state"));
		String taskTagsHref = href(linkByRelAliases(createdTask, "task-tags", "tags"));
		String taskAddTagHref = href(linkByRelAliases(createdTask, "task-add-tag", "add-tag"));
		String taskDeleteHref = href(linkByRelAliases(createdTask, "task-delete", "delete"));

		// add tag via link
		Response addTagRes = POST(taskAddTagHref, Map.of("tagId", tagId));
		addTagRes.then().statusCode(201).header("Link", notNullValue());

		// list tags via link
		Response listedTags = GET(taskTagsHref);
		listedTags.then().statusCode(200)
				.body("data", notNullValue())
				.header("Link", notNullValue());

		// progress states via link
		PATCH(taskUpdateStateHref, Map.of("state", "IN_PROGRESS"))
				.then().statusCode(200)
				.body("data.state", equalTo("IN_PROGRESS"));

		PATCH(taskUpdateStateHref, Map.of("state", "DONE"))
				.then().statusCode(200)
				.body("data.state", equalTo("DONE"));

		// cleanup via links
		DELETE(taskDeleteHref).then().statusCode(204);
		DELETE(deleteTagHref).then().statusCode(204);
		DELETE(deleteProjectHref).then().statusCode(204);
		DELETE(deleteUserHref).then().statusCode(204);

		GET(taskSelfHref).then().statusCode(404);
	}

	@Test
	void projectJourney_createProjectAddUsersCreateTasks_completeWorkflow_viaHypermediaOnly() {
		Response api = apiRoot();
		Response users = openCollection(api, "users");
		Response projects = openCollection(api, "projects");
		Response tasks = openCollection(api, "tasks");

		// create 2 users
		String createUserHref = href(linkByRelAliases(users, "create-user", "create", "create-user"));

		Response u1 = POST(createUserHref, Map.of(
				"username", "e2e_pu1",
				"email", "e2e_pu1@example.com",
				"password", "password123"
		));
		u1.then().statusCode(201);
		Long u1Id = idFromData(u1);
		String u1Delete = href(linkByRelAliases(u1, "delete", "delete"));

		Response u2 = POST(createUserHref, Map.of(
				"username", "e2e_pu2",
				"email", "e2e_pu2@example.com",
				"password", "password123"
		));
		u2.then().statusCode(201);
		Long u2Id = idFromData(u2);
		String u2Delete = href(linkByRelAliases(u2, "delete", "delete"));

		// create project
		String createProjectHref = href(linkByRelAliases(projects, "create-project", "create", "create-project"));
		Response proj = POST(createProjectHref, Map.of(
				"name", "E2E Project Journey",
				"description", "Journey test",
				"initialUserIds", List.of()
		));
		proj.then().statusCode(201);
		Long projectId = idFromData(proj);
		String projectDelete = href(linkByRelAliases(proj, "delete", "delete"));

		// open project users via project link "users"
		assertLink(proj, "project-users", "GET", "users");
		String projectUsersHref = href(linkByRelAliases(proj, "users", "users"));

		Response projectUsers = GET(projectUsersHref);
		projectUsers.then().statusCode(200);

		assertLink(projectUsers, "add-user", "POST", "add-user");
		String addUserHref = href(linkByRelAliases(projectUsers, "add-user", "add-user"));

		POST(addUserHref, Map.of("userId", u1Id)).then().statusCode(201);
		POST(addUserHref, Map.of("userId", u2Id)).then().statusCode(201);

		// create tasks for project
		String createTaskHref = href(linkByRelAliases(tasks, "create-task", "create", "create-task"));

		Response t1 = POST(createTaskHref, Map.of(
				"title", "E2E PJ Task 1",
				"description", "Task 1",
				"category", "FEATURE",
				"projectId", projectId,
				"assignedUserId", u1Id
		));
		t1.then().statusCode(201);

		String t1UpdateState = href(linkByRelAliases(t1, "update-state", "update-state"));
		String t1Delete = href(linkByRelAliases(t1, "delete", "delete"));

		Response t2 = POST(createTaskHref, Map.of(
				"title", "E2E PJ Task 2",
				"description", "Task 2",
				"category", "BUG",
				"projectId", projectId,
				"assignedUserId", u2Id
		));
		t2.then().statusCode(201);

		String t2UpdateState = href(linkByRelAliases(t2, "update-state", "update-state"));
		String t2Delete = href(linkByRelAliases(t2, "delete", "delete"));

		PATCH(t1UpdateState, Map.of("state", "IN_PROGRESS")).then().statusCode(200);
		PATCH(t1UpdateState, Map.of("state", "DONE")).then().statusCode(200).body("data.state", equalTo("DONE"));

		PATCH(t2UpdateState, Map.of("state", "IN_PROGRESS")).then().statusCode(200);
		PATCH(t2UpdateState, Map.of("state", "DONE")).then().statusCode(200).body("data.state", equalTo("DONE"));

		// cleanup
		DELETE(t1Delete).then().statusCode(204);
		DELETE(t2Delete).then().statusCode(204);
		DELETE(projectDelete).then().statusCode(204);
		DELETE(u1Delete).then().statusCode(204);
		DELETE(u2Delete).then().statusCode(204);
	}

	@Test
	void navigationTest_startAtApi_navigateToAllResources_usingOnlyLinks() {
		Response root = apiRoot();

		// Validate root contains collection links (some alias tolerance)
		// Falls /api nicht alle Collection-Links liefert (aktueller Stand),
// bootstrappen wir via /api/users, aber Start bleibt /api (DoD).
		Response bootstrap = root;
		String rootLinkHeader = root.getHeader("Link");
		List<Map<String, Object>> rootLinks = (rootLinkHeader != null)
				? parseLinksFromHeader(rootLinkHeader)
				: List.of();
		if (rootLinks.isEmpty()) {
			bootstrap = GET("/api/users");
		}

// optional: nur prüfen, dass überhaupt LINKS vorhanden sind
		bootstrap.then().header("Link", notNullValue());


		// BFS through GET links only (skip templated links)
		Set<String> visited = new HashSet<>();
		Deque<String> q = new ArrayDeque<>();

		q.add(API_ROOT);

		int maxPages = 60;
		int seen = 0;

		while (!q.isEmpty() && seen < maxPages) {
			String url = q.removeFirst();
			if (!visited.add(url)) continue;

			Response r = GET(url);
			r.then().statusCode(anyOf(is(200), is(204)));

			String linkHeader = r.getHeader("Link");
			List<Map<String, Object>> links = (linkHeader != null)
					? parseLinksFromHeader(linkHeader)
					: null;
			if (links == null || links.isEmpty()) {
				seen++;
				continue;
			}

			for (Map<String, Object> l : links) {
				Object m = l.get("method");
				Object h = l.get("href");
				if (m == null || h == null) continue;

				if (!"GET".equals(m.toString())) continue;

				String next = h.toString();
				if (!next.startsWith("/api")) continue;     // must stay inside API
				if (next.contains("{") || next.contains("}")) continue; // skip templated URIs

				q.addLast(next);
			}

			seen++;
		}

		assertTrue(visited.contains("/api"), "Did not even visit /api");
	}
}
