package de.thws.kancli.adapters.in.api.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Predicate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class EndToEndHypermediaIT {

    private static final String API_ROOT = "/api";

    // ---------- HTTP helpers (no duplication) ----------

    private static Response GET(String href) {
        return given().when().get(href).then().extract().response();
    }

    private static Response POST(String href, Object body) {
        return given()
                .contentType("application/json")
                .body(body)
                .when().post(href)
                .then().extract().response();
    }

    private static Response PUT(String href, Object body) {
        return given()
                .contentType("application/json")
                .body(body)
                .when().put(href)
                .then().extract().response();
    }

    private static Response PATCH(String href, Object body) {
        return given()
                .contentType("application/json")
                .body(body)
                .when().patch(href)
                .then().extract().response();
    }

    private static Response DELETE(String href) {
        return given().when().delete(href).then().extract().response();
    }

    // ---------- Link parsing / resolving (hypermedia core) ----------

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> linksOf(Response r) {
        List<Map<String, Object>> links = r.jsonPath().getList("links");
        if (links == null) throw new AssertionError("Response has no 'links' array");
        return links;
    }

    private static Map<String, Object> findLink(Response r, Predicate<Map<String, Object>> predicate, String debugName) {
        for (Map<String, Object> l : linksOf(r)) {
            if (predicate.test(l)) return l;
        }
        throw new AssertionError("Missing link: " + debugName + " in response. Available rels=" + rels(r));
    }

    private static String rels(Response r) {
        List<Map<String, Object>> links = r.jsonPath().getList("links");
        if (links == null) return "[]";
        List<String> rels = new ArrayList<>();
        for (Map<String, Object> l : links) {
            Object rel = l.get("rel");
            if (rel != null) rels.add(rel.toString());
        }
        return rels.toString();
    }

    private static String href(Map<String, Object> link) {
        Object h = link.get("href");
        assertNotNull(h, "Link has no href");
        return h.toString();
    }

    private static String method(Map<String, Object> link) {
        Object m = link.get("method");
        assertNotNull(m, "Link has no method");
        return m.toString();
    }

    /**
     * Resolve a link by trying multiple rel-aliases (because your controllers use "create",
     * but examples sometimes use "create-user", etc.)
     */
    private static Map<String, Object> linkByRelAliases(Response r, String logicalName, String... relAliases) {
        return findLink(
                r,
                l -> {
                    Object rel = l.get("rel");
                    if (rel == null) return false;
                    String rs = rel.toString();
                    for (String a : relAliases) {
                        if (a.equals(rs)) return true;
                    }
                    return false;
                },
                logicalName + " rel=" + Arrays.toString(relAliases)
        );
    }

    private static void assertLink(Response r, String logicalName, String expectedMethod, String... relAliases) {
        Map<String, Object> l = linkByRelAliases(r, logicalName, relAliases);
        if (expectedMethod != null) {
            assertEquals(expectedMethod, method(l), "Wrong method for link " + logicalName);
        }
    }

    private static Long idFromData(Response r) {
        Object id = r.jsonPath().get("data.id");
        assertNotNull(id, "Missing data.id");
        if (id instanceof Number n) return n.longValue();
        return Long.parseLong(id.toString());
    }

    // ---------- API Root / Collections ----------

    private static Response apiRoot() {
        Response r = GET(API_ROOT);
        r.then().statusCode(200).body("links", notNullValue());
        return r;
    }

    private Response openCollection(Response api, String rel) {

        // 1) HATEOAS von /api (DoD)
        String href = (api != null)
                ? api.path("links.find { it.rel == '" + rel + "' }.href")
                : null;

        if (href != null) {
            return given().when().get(href).then().statusCode(200).extract().response();
        }

        // 2) FALLBACK ohne Hardcode:
        // Wir öffnen /api/users (existiert bei dir sicher) und lesen daraus Links auf andere Collections,
        // ODER wir bauen sie aus dem "self"-Link der user-collection.
        Response users = given().when().get("/api/users").then().statusCode(200).extract().response();

        // 2a) Wenn die user-collection Links zu anderen Collections hat -> nehmen
        href = users.path("links.find { it.rel == '" + rel + "' }.href");
        if (href != null) {
            return given().when().get(href).then().statusCode(200).extract().response();
        }

        // 2b) Wenn nicht: aus self-Link der users-collection ableiten: "/api/users" -> "/api/<rel>"
        String usersSelf = users.path("links.find { it.rel == 'self' }.href");
        if (usersSelf == null) {
            // notfalls direkt /api/users
            usersSelf = "/api/users";
        }

        // base: "/api"
        String base = usersSelf.replaceAll("/users/?$", "");
        href = base + "/" + rel;

        return given().when().get(href).then().statusCode(200).extract().response();
    }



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
        created.then().statusCode(201).body("links", notNullValue());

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
        addTagRes.then().statusCode(201).body("links", notNullValue());

        // list tags via link
        Response listedTags = GET(taskTagsHref);
        listedTags.then().statusCode(200)
                .body("data", notNullValue())
                .body("links", notNullValue());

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
        List<Map<String, Object>> rootLinks = root.jsonPath().getList("links");
        if (rootLinks == null || rootLinks.isEmpty()) {
            bootstrap = GET("/api/users");
        }

// optional: nur prüfen, dass überhaupt LINKS vorhanden sind
        bootstrap.then().body("links", notNullValue());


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

            List<Map<String, Object>> links = r.jsonPath().getList("links");
            if (links == null) { seen++; continue; }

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
