package de.thws.kancli.adapters.in.api.controller;

import io.restassured.response.Response;

import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;

public abstract class HypermediaTestBase {

	protected static final String API_ROOT = "/api";

	// ---------- HTTP helpers ----------

	protected static Response GET(String href) {
		return given().when().get(href).then().extract().response();
	}

	protected static Response POST(String href, Object body) {
		return given()
				.contentType("application/json")
				.body(body)
				.when().post(href)
				.then().extract().response();
	}

	protected static Response PUT(String href, Object body) {
		return given()
				.contentType("application/json")
				.body(body)
				.when().put(href)
				.then().extract().response();
	}

	protected static Response PATCH(String href, Object body) {
		return given()
				.contentType("application/json")
				.body(body)
				.when().patch(href)
				.then().extract().response();
	}

	protected static Response DELETE(String href) {
		return given().when().delete(href).then().extract().response();
	}

	// ---------- Link parsing / resolving ----------

	protected static List<Map<String, Object>> parseLinksFromHeader(String linkHeader) {
		if (linkHeader == null || linkHeader.isBlank()) return List.of();
		List<Map<String, Object>> result = new ArrayList<>();
		for (String part : linkHeader.split(",\\s*(?=<)")) {
			Map<String, Object> link = new HashMap<>();
			Matcher hrefMatcher = Pattern.compile("<([^>]+)>").matcher(part);
			if (hrefMatcher.find()) link.put("href", hrefMatcher.group(1));
			Matcher relMatcher = Pattern.compile("rel=\"([^\"]+)\"").matcher(part);
			if (relMatcher.find()) link.put("rel", relMatcher.group(1));
			Matcher typeMatcher = Pattern.compile("method=\"([^\"]+)\"").matcher(part);
			if (typeMatcher.find()) link.put("method", typeMatcher.group(1));
			result.add(link);
		}
		return result;
	}

	@SuppressWarnings("unchecked")
	protected static List<Map<String, Object>> linksOf(Response r) {
		String linkHeader = r.getHeader("Link");
		if (linkHeader == null || linkHeader.isBlank()) {
			throw new AssertionError("Response has no 'Link' header");
		}
		return parseLinksFromHeader(linkHeader);
	}

	protected static Map<String, Object> findLink(Response r, Predicate<Map<String, Object>> predicate, String debugName) {
		for (Map<String, Object> l : linksOf(r)) {
			if (predicate.test(l)) return l;
		}
		throw new AssertionError("Missing link: " + debugName + " in response. Available rels=" + rels(r));
	}

	protected static String rels(Response r) {
		String linkHeader = r.getHeader("Link");
		if (linkHeader == null || linkHeader.isBlank()) return "[]";
		List<Map<String, Object>> links = parseLinksFromHeader(linkHeader);
		List<String> rels = new ArrayList<>();
		for (Map<String, Object> l : links) {
			Object rel = l.get("rel");
			if (rel != null) rels.add(rel.toString());
		}
		return rels.toString();
	}

	protected static String href(Map<String, Object> link) {
		Object h = link.get("href");
		assertNotNull(h, "Link has no href");
		return h.toString();
	}

	protected static String method(Map<String, Object> link) {
		Object m = link.get("method");
		assertNotNull(m, "Link has no method");
		return m.toString();
	}

	protected static Map<String, Object> linkByRelAliases(Response r, String logicalName, String... relAliases) {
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

	protected static void assertLink(Response r, String logicalName, String expectedMethod, String... relAliases) {
		Map<String, Object> l = linkByRelAliases(r, logicalName, relAliases);
		if (expectedMethod != null) {
			assertEquals(expectedMethod, method(l), "Wrong method for link " + logicalName);
		}
	}

	protected static Long idFromData(Response r) {
		Object id = r.jsonPath().get("data.id");
		assertNotNull(id, "Missing data.id");
		if (id instanceof Number n) return n.longValue();
		return Long.parseLong(id.toString());
	}

	// ---------- API Root / Collections ----------

	protected static Response apiRoot() {
		Response r = GET(API_ROOT);
		r.then().statusCode(200).header("Link", notNullValue());
		return r;
	}

	protected Response openCollection(Response api, String rel) {
		String href = null;
		if (api != null) {
			String linkHeader = api.getHeader("Link");
			if (linkHeader != null) {
				List<Map<String, Object>> links = parseLinksFromHeader(linkHeader);
				for (Map<String, Object> link : links) {
					if (rel.equals(link.get("rel"))) {
						href = (String) link.get("href");
						break;
					}
				}
			}
		}

		if (href != null) {
			return given().when().get(href).then().statusCode(200).extract().response();
		}

		Response users = given().when().get("/api/users").then().statusCode(200).extract().response();

		String usersLinkHeader = users.getHeader("Link");
		if (usersLinkHeader != null) {
			List<Map<String, Object>> links = parseLinksFromHeader(usersLinkHeader);
			for (Map<String, Object> link : links) {
				if (rel.equals(link.get("rel"))) {
					href = (String) link.get("href");
					break;
				}
			}
		}
		if (href != null) {
			return given().when().get(href).then().statusCode(200).extract().response();
		}

		String usersSelf = null;
		if (usersLinkHeader != null) {
			List<Map<String, Object>> links = parseLinksFromHeader(usersLinkHeader);
			for (Map<String, Object> link : links) {
				if ("self".equals(link.get("rel"))) {
					usersSelf = (String) link.get("href");
					break;
				}
			}
		}
		if (usersSelf == null) {
			usersSelf = "/api/users";
		}

		String base = usersSelf.replaceAll("/users/?$", "");
		href = base + "/" + rel;

		return given().when().get(href).then().statusCode(200).extract().response();
	}
}
