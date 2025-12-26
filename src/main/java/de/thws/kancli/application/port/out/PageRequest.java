package de.thws.kancli.application.port.out;

public record PageRequest(int page, int size) {
	public static final int DEFAULT_SIZE = 20;
	public static final int MAX_SIZE = 100;

	public PageRequest {
		if (page < 0) page = 0;
		if (size < 1) size = DEFAULT_SIZE;
		if (size > MAX_SIZE) size = MAX_SIZE;
	}

	public static PageRequest of(int page, int size) {
		return new PageRequest(page, size);
	}

	public static PageRequest firstPage() {
		return new PageRequest(0, DEFAULT_SIZE);
	}

	public int offset() {
		return page * size;
	}
}