package de.thws.kancli.adapters.in.api;

import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.application.port.out.Page;
import jakarta.ws.rs.core.UriInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LinkBuilder {

	private final UriInfo uriInfo;

	public LinkBuilder(UriInfo uriInfo) {
		this.uriInfo = uriInfo;
	}

	public String buildUri(String path) {
		return uriInfo.getBaseUriBuilder()
				.path(path)
				.build()
				.toString();
	}

	public String buildUri(String path, Object... params) {
		return uriInfo.getBaseUriBuilder()
				.path(path)
				.build(params)
				.toString();
	}

	public Link self(String path) {
		return new Link("self", buildUri(path), "GET");
	}

	public List<Link> paginationLinks(String basePath, Page<?> page,
									  Map<String, String> queryParams) {
		List<Link> links = new ArrayList<>();

		// Self
		links.add(new Link("self", buildPageUri(basePath, page.pageNumber(),
				page.pageSize(), queryParams), "GET"));

		// First
		links.add(new Link("first", buildPageUri(basePath, 0,
				page.pageSize(), queryParams), "GET"));

		// Last
		if (page.totalPages() > 0) {
			links.add(new Link("last", buildPageUri(basePath, page.totalPages() - 1,
					page.pageSize(), queryParams), "GET"));
		}

		// Prev
		if (page.hasPrevious()) {
			links.add(new Link("prev", buildPageUri(basePath, page.pageNumber() - 1,
					page.pageSize(), queryParams), "GET"));
		}

		// Next
		if (page.hasNext()) {
			links.add(new Link("next", buildPageUri(basePath, page.pageNumber() + 1,
					page.pageSize(), queryParams), "GET"));
		}

		return links;
	}

	private String buildPageUri(String basePath, int page, int size,
								Map<String, String> queryParams) {
		var builder = uriInfo.getBaseUriBuilder()
				.path(basePath)
				.queryParam("page", page)
				.queryParam("size", size);

		queryParams.forEach(builder::queryParam);

		return builder.build().toString();
	}
}
