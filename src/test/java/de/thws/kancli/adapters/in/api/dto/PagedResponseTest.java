package de.thws.kancli.adapters.in.api.dto;

import de.thws.kancli.application.port.out.Page;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PagedResponseTest {

	@Test
	void shouldCreatePagedResponseFromPage() {
		Page<String> page = new Page<>(
				List.of("item1", "item2"),
				1,
				10,
				25L,
				3
		);
		List<String> mappedContent = List.of("mapped1", "mapped2");
		List<Link> links = List.of(
				new Link("self", "/api/items?page=1", Method.GET, null),
				new Link("next", "/api/items?page=2", Method.GET, null)
		);

		PagedResponse<String> response = PagedResponse.from(page, mappedContent, links);

		assertEquals(mappedContent, response.getContent());
		assertEquals(1, response.getPage());
		assertEquals(10, response.getSize());
		assertEquals(25L, response.getTotalElements());
		assertEquals(3, response.getTotalPages());
		assertEquals(links, response.getLinks());
	}

	@Test
	void shouldCreateEmptyPagedResponse() {
		PagedResponse<String> response = new PagedResponse<>();

		assertNull(response.getContent());
		assertEquals(0, response.getPage());
		assertEquals(0, response.getSize());
		assertEquals(0L, response.getTotalElements());
		assertEquals(0, response.getTotalPages());
		assertNull(response.getLinks());
	}

	@Test
	void shouldSetAndGetContent() {
		PagedResponse<String> response = new PagedResponse<>();
		List<String> content = List.of("item1", "item2");

		response.setContent(content);

		assertEquals(content, response.getContent());
	}

	@Test
	void shouldSetAndGetPage() {
		PagedResponse<String> response = new PagedResponse<>();

		response.setPage(2);

		assertEquals(2, response.getPage());
	}

	@Test
	void shouldSetAndGetSize() {
		PagedResponse<String> response = new PagedResponse<>();

		response.setSize(20);

		assertEquals(20, response.getSize());
	}

	@Test
	void shouldSetAndGetTotalElements() {
		PagedResponse<String> response = new PagedResponse<>();

		response.setTotalElements(100L);

		assertEquals(100L, response.getTotalElements());
	}

	@Test
	void shouldSetAndGetTotalPages() {
		PagedResponse<String> response = new PagedResponse<>();

		response.setTotalPages(5);

		assertEquals(5, response.getTotalPages());
	}

	@Test
	void shouldSetAndGetLinks() {
		PagedResponse<String> response = new PagedResponse<>();
		List<Link> links = List.of(
				new Link("self", "/api/items", Method.GET, null),
				new Link("first", "/api/items?page=0", Method.GET, null)
		);

		response.setLinks(links);

		assertEquals(links, response.getLinks());
	}

	@Test
	void shouldHandleNullContent() {
		Page<String> page = new Page<>(
				null,
				0,
				10,
				0L,
				0
		);

		PagedResponse<String> response = PagedResponse.from(page, null, List.of());

		assertNull(response.getContent());
	}

	@Test
	void shouldHandleEmptyLinks() {
		Page<String> page = new Page<>(
				List.of(),
				0,
				10,
				0L,
				0
		);
		List<Link> emptyLinks = List.of();

		PagedResponse<String> response = PagedResponse.from(page, List.of(), emptyLinks);

		assertEquals(emptyLinks, response.getLinks());
	}
}