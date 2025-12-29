package de.thws.kancli.adapters.in.api.dto;

public record Link(
		String rel,
		String href,
		String method,
		String title
) {
	public Link(String rel, String href, String method) {
		this(rel, href, method, null);
	}
}
