package de.thws.kancli.adapters.in.api.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HypermediaResponseTest {

	@Test
	void shouldCreateEmptyHypermediaResponse() {
		HypermediaResponse<String> response = new HypermediaResponse<>();

		assertNull(response.getData());
		assertNotNull(response.getLinks());
		assertTrue(response.getLinks().isEmpty());
	}

	@Test
	void shouldCreateHypermediaResponseWithData() {
		String data = "test data";
		HypermediaResponse<String> response = new HypermediaResponse<>(data);

		assertEquals(data, response.getData());
		assertNotNull(response.getLinks());
		assertTrue(response.getLinks().isEmpty());
	}

	@Test
	void shouldSetAndGetData() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		String data = "new data";

		response.setData(data);

		assertEquals(data, response.getData());
	}

	@Test
	void shouldAddLinkObject() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		Link link = new Link("self", "/api/resource/1", Method.GET, "Self");

		HypermediaResponse<String> result = response.addLink(link);

		assertSame(response, result);
		assertEquals(1, response.getLinks().size());
		assertEquals(link, response.getLinks().getFirst());
	}

	@Test
	void shouldAddLinkWithParameters() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		String[] def = {"edit", "/api/resource", "Edit Resource"};
		var method = Method.PUT;

		HypermediaResponse<String> result = response.addLink(def[0], def[1], method, def[2]);

		assertSame(response, result);
		assertEquals(1, response.getLinks().size());

		Link addedLink = response.getLinks().getFirst();
		assertEquals(def[0], addedLink.rel());
		assertEquals(def[1], addedLink.href());
		assertEquals(method, addedLink.method());
		assertEquals(def[2], addedLink.title());
	}

	@Test
	void shouldAddMultipleLinks() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		Link link1 = new Link("self", "/api/resource/1", Method.GET, "Self");
		Link link2 = new Link("edit", "/api/resource/1", Method.PUT, "Edit");

		response.addLink(link1)
				.addLink(link2);

		assertEquals(2, response.getLinks().size());
		assertEquals(link1, response.getLinks().get(0));
		assertEquals(link2, response.getLinks().get(1));
	}

	@Test
	void shouldChainLinkAdditions() {
		HypermediaResponse<String> response = new HypermediaResponse<>("data");

		HypermediaResponse<String> result = response
				.addLink("self", "/api/resource/1", Method.GET, "Self")
				.addLink("edit", "/api/resource/1", Method.PUT, "Edit")
				.addLink("delete", "/api/resource/1", Method.DELETE, "Delete");

		assertSame(response, result);
		assertEquals(3, response.getLinks().size());
	}

	@Test
	void shouldSetLinks() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		List<Link> links = List.of(
				new Link("self", "/api/resource/1", Method.GET, "Self"),
				new Link("edit", "/api/resource/1", Method.PUT, "Edit")
		);

		response.setLinks(links);

		assertEquals(links, response.getLinks());
	}

	@Test
	void shouldReplaceLinksWhenSet() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		response.addLink("initial", "/api/initial", Method.GET, "init");

		List<Link> newLinks = List.of(
				new Link("self", "/api/resource/1", Method.GET, "Self")
		);
		response.setLinks(newLinks);

		assertEquals(1, response.getLinks().size());
		assertEquals(newLinks, response.getLinks());
	}

	@Test
	void shouldHandleNullData() {
		HypermediaResponse<String> response = new HypermediaResponse<>(null);

		assertNull(response.getData());
		assertNotNull(response.getLinks());
	}

	@Test
	void shouldHandleComplexDataTypes() {
		record TestData(String name, int value) {
		}
		TestData data = new TestData("test", 42);

		HypermediaResponse<TestData> response = new HypermediaResponse<>(data);

		assertEquals(data, response.getData());
		assertEquals("test", response.getData().name());
		assertEquals(42, response.getData().value());
	}
}