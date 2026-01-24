package de.thws.kancli.adapters.in.api.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HypermediaResponseTest {

	@Test
	void shouldCreateEmptyHypermediaResponse() {
		HypermediaResponse<String> response = new HypermediaResponse<>();

		assertNull(response.getData());
	}

	@Test
	void shouldCreateHypermediaResponseWithData() {
		String data = "test data";
		HypermediaResponse<String> response = new HypermediaResponse<>(data);

		assertEquals(data, response.getData());
	}

	@Test
	void shouldSetAndGetData() {
		HypermediaResponse<String> response = new HypermediaResponse<>();
		String data = "new data";

		response.setData(data);

		assertEquals(data, response.getData());
	}

	@Test
	void shouldHandleNullData() {
		HypermediaResponse<String> response = new HypermediaResponse<>(null);

		assertNull(response.getData());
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