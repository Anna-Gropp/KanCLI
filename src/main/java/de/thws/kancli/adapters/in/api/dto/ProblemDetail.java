package de.thws.kancli.adapters.in.api.dto;

public record ProblemDetail(
		String type,
		String title,
		int status,
		String detail,
		String instance
) {
	public static ProblemDetail of(int status, String title, String detail, String instance) {
		String type = "about:blank"; // Default per RFC 7807
		return new ProblemDetail(type, title, status, detail, instance);
	}
}
