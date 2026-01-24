package de.thws.kancli.adapters.in.api;

import de.thws.kancli.adapters.in.api.dto.APIPath;
import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.adapters.in.api.dto.Method;
import de.thws.kancli.application.port.out.Page;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record LinkBuilder(UriInfo uriInfo) {

	private static Link buildLink(String rel, UriBuilder builder, int page, String title) {
		return new Link(
				rel,
				buildPage(builder, page),
				Method.GET,
				title
		);
	}

	private static String buildPage(UriBuilder builder, int page) {
		return builder
				.queryParam("page", page)
				.build()
				.toString();
	}

	public String buildUri(String path) {
		return uriInfo
				.getBaseUriBuilder()
				.path(path)
				.build()
				.toString();
	}

	public String buildUri(APIPath path) {
		return buildUri(path.toString());
	}

	public String buildUri(APIPath base, APIPath path) {
		return buildUri("" + base + path);
	}

	public String buildUri(String path, Object... params) {
		return uriInfo
				.getBaseUriBuilder()
				.path(path)
				.build(params)
				.toString();
	}

	public Link self(String path) {
		return new Link("self", buildUri(path), Method.GET, "self");
	}

	public List<Link> paginationLinks(
			String basePath,
			Page<?> page,
			Map<String, String> queryParams
	) {
		List<Link> links = new ArrayList<>();

		UriBuilder builder = uriInfo.getBaseUriBuilder()
				.path(basePath)
				.queryParam("size", page.pageSize());
		queryParams.forEach(builder::queryParam);

		links.add(buildLink("self", builder, page.pageNumber(), "Self"));
		links.add(buildLink("first", builder, 0, "First Page"));

		if (page.totalPages() > 0) {
			links.add(buildLink("last", builder, page.totalPages() - 1, "Last Page"));
		}

		if (page.hasPrevious()) {
			links.add(buildLink("prev", builder, page.pageNumber() - 1, "Previous Page"));
		}

		if (page.hasNext()) {
			links.add(buildLink("next", builder, page.pageNumber() + 1, "Next Page"));
		}

		return links;
	}

	public static String toLinkHeader(Link link) {
		return String.format("<%s>; rel=\"%s\"; type=\"application/json\"; method=\"%s\"; title=\"%s\"",
				link.href(), link.rel(), link.method().name(), link.title());
	}

	public static String toLinkHeader(List<Link> links) {
		return links.stream()
				.map(LinkBuilder::toLinkHeader)
				.collect(Collectors.joining(", "));
	}
}
