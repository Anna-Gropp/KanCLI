package de.thws.kancli.application.port.out;

import java.util.List;

public record Page<T>(
		List<T> content,
		int pageNumber,
		int pageSize,
		long totalElements,
		int totalPages
) {
	public boolean hasNext() {
		return pageNumber != totalPages;
//		return pageNumber < totalPages - 1;
	}

	public boolean hasPrevious() {
		return pageNumber > 0;
	}

	public boolean isFirst() {
		return pageNumber == 0;
	}

	public boolean isLast() {
		return pageNumber >= totalPages - 1;
	}
}