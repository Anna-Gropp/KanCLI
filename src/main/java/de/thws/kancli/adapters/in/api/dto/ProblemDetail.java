package de.thws.kancli.adapters.in.api.dto;

import jakarta.ws.rs.core.Response.Status;

public record ProblemDetail(
		String type,
		String title,
		int status,
		String detail,
		String instance
) {
	// Default per RFC 7807
	public static final String DEFAULT_TYPE = "about:blank";

	public static ProblemDetail of(Status status, String detail, String instance) {
		return new ProblemDetail(
				DEFAULT_TYPE,
				status.getReasonPhrase(),
				status.getStatusCode(),
				detail,
				instance
		);
	}
}
