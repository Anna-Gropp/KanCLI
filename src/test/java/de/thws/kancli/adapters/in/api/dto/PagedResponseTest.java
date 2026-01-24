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

		PagedResponse<String> response = PagedResponse.from(page, mappedContent);

		assertEquals(mappedContent, response.getContent());
		assertEquals(1, response.getPage());
		assertEquals(10, response.getSize());
		assertEquals(25L, response.getTotalElements());
		assertEquals(3, response.getTotalPages());
	}

	@Test
	void shouldCreateEmptyPagedResponse() {
		PagedResponse<String> response = new PagedResponse<>();

		assertNull(response.getContent());
		assertEquals(0, response.getPage());
		assertEquals(0, response.getSize());
		assertEquals(0L, response.getTotalElements());
		assertEquals(0, response.getTotalPages());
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
	void shouldHandleNullContent() {
		Page<String> page = new Page<>(
				null,
				0,
				10,
				0L,
				0
		);

		PagedResponse<String> response = PagedResponse.from(page, null);

		assertNull(response.getContent());
	}
}