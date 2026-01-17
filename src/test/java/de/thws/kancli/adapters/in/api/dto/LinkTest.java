package de.thws.kancli.adapters.in.api.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LinkTest {

	@Test
	void shouldCreateLinkWithAllParameters() {
		Link link = new Link("self", "/api/users/1", Method.GET, "User Details");

		assertEquals("self", link.rel());
		assertEquals("/api/users/1", link.href());
		assertEquals(Method.GET, link.method());
		assertEquals("User Details", link.title());
	}

	@Test
	void shouldCreateLinkWithoutTitle() {
		String[] def = {"edit", "/api/users/1", null};
		var method = Method.PUT;
		Link link = new Link(def[0], def[1], method, def[2]);

		assertEquals(def[0], link.rel());
		assertEquals(def[1], link.href());
		assertEquals(method, link.method());
		assertNull(link.title());
	}

	@Test
	void shouldAcceptNullValues() {
		Link link = new Link(null, null, null, null);

		assertNull(link.rel());
		assertNull(link.href());
		assertNull(link.method());
		assertNull(link.title());
	}

	@Test
	void shouldSupportEquality() {
		Link link1 = new Link("self", "/api/users/1", Method.GET, "User Details");
		Link link2 = new Link("self", "/api/users/1", Method.GET, "User Details");
		Link link3 = new Link("edit", "/api/users/1", Method.PUT, "Edit User");

		assertEquals(link1, link2);
		assertNotEquals(link1, link3);
	}

	@Test
	void shouldSupportHashCode() {
		Link link1 = new Link("self", "/api/users/1", Method.GET, "User Details");
		Link link2 = new Link("self", "/api/users/1", Method.GET, "User Details");

		assertEquals(link1.hashCode(), link2.hashCode());
	}

	@Test
	void shouldHaveStringRepresentation() {
		Link link = new Link("self", "/api/users/1", Method.GET, "User Details");

		String toString = link.toString();
		assertNotNull(toString);
		assertTrue(toString.contains("self"));
		assertTrue(toString.contains("/api/users/1"));
		assertTrue(toString.contains("GET"));
		assertTrue(toString.contains("User Details"));
	}
}