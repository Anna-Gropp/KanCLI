package de.thws.kancli.adapters.in.api;

import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.adapters.in.api.dto.Method;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LinkBuilderTest {

	@Test
	void shouldFormatSingleLinkToHeader() {
		Link link = new Link("self", "/api/resource/1", Method.GET, "Self");

		String header = LinkBuilder.toLinkHeader(link);

		assertEquals("</api/resource/1>; rel=\"self\"; type=\"application/json\"; method=\"GET\"; title=\"Self\"", header);
	}

	@Test
	void shouldFormatLinkWithPostMethod() {
		Link link = new Link("create", "/api/resources", Method.POST, "Create Resource");

		String header = LinkBuilder.toLinkHeader(link);

		assertEquals("</api/resources>; rel=\"create\"; type=\"application/json\"; method=\"POST\"; title=\"Create Resource\"", header);
	}

	@Test
	void shouldFormatLinkWithPutMethod() {
		Link link = new Link("update", "/api/resource/1", Method.PUT, "Update Resource");

		String header = LinkBuilder.toLinkHeader(link);

		assertEquals("</api/resource/1>; rel=\"update\"; type=\"application/json\"; method=\"PUT\"; title=\"Update Resource\"", header);
	}

	@Test
	void shouldFormatLinkWithDeleteMethod() {
		Link link = new Link("delete", "/api/resource/1", Method.DELETE, "Delete Resource");

		String header = LinkBuilder.toLinkHeader(link);

		assertEquals("</api/resource/1>; rel=\"delete\"; type=\"application/json\"; method=\"DELETE\"; title=\"Delete Resource\"", header);
	}

	@Test
	void shouldFormatLinkWithPatchMethod() {
		Link link = new Link("update-state", "/api/task/1/state", Method.PATCH, "Update State");

		String header = LinkBuilder.toLinkHeader(link);

		assertEquals("</api/task/1/state>; rel=\"update-state\"; type=\"application/json\"; method=\"PATCH\"; title=\"Update State\"", header);
	}

	@Test
	void shouldFormatMultipleLinksToHeader() {
		List<Link> links = List.of(
				new Link("self", "/api/resource/1", Method.GET, "Self"),
				new Link("edit", "/api/resource/1", Method.PUT, "Edit")
		);

		String header = LinkBuilder.toLinkHeader(links);

		assertEquals(
				"</api/resource/1>; rel=\"self\"; type=\"application/json\"; method=\"GET\"; title=\"Self\", " +
				"</api/resource/1>; rel=\"edit\"; type=\"application/json\"; method=\"PUT\"; title=\"Edit\"",
				header
		);
	}

	@Test
	void shouldReturnEmptyStringForEmptyLinkList() {
		List<Link> links = List.of();

		String header = LinkBuilder.toLinkHeader(links);

		assertEquals("", header);
	}

	@Test
	void shouldFormatThreeLinksToHeader() {
		List<Link> links = List.of(
				new Link("self", "/api/items", Method.GET, "Self"),
				new Link("create", "/api/items", Method.POST, "Create"),
				new Link("first", "/api/items?page=0", Method.GET, "First Page")
		);

		String header = LinkBuilder.toLinkHeader(links);

		assertTrue(header.contains("rel=\"self\""));
		assertTrue(header.contains("rel=\"create\""));
		assertTrue(header.contains("rel=\"first\""));
		assertEquals(2, header.chars().filter(c -> c == ',').count());
	}
}
