package de.thws.kancli.adapters.in.api.dto;

public record Link(
		String rel,
		String href,
		Method method,
		String title
) {
	public Link(String rel, String href, Method method) {
		this(rel, href, method, null);
	}
}
