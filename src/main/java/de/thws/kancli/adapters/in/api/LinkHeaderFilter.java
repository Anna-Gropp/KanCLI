package de.thws.kancli.adapters.in.api;

import de.thws.kancli.adapters.in.api.dto.HypermediaResponse;
import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.adapters.in.api.dto.PagedResponse;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

@Provider
public class LinkHeaderFilter implements ContainerResponseFilter {

	@Override
	public void filter(ContainerRequestContext requestContext,
					   ContainerResponseContext responseContext) {
		Object entity = responseContext.getEntity();
		if (entity == null) {
			return;
		}

		List<Link> links = extractLinks(entity);
		if (links != null && !links.isEmpty()) {
			String linkHeader = LinkBuilder.toLinkHeader(links);
			responseContext.getHeaders().putSingle("Link", linkHeader);
		}
	}

	private List<Link> extractLinks(Object entity) {
		if (entity instanceof HypermediaResponse<?> hr) {
			return hr.getLinks();
		}
		else if (entity instanceof PagedResponse<?> pr) {
			return pr.getLinks();
		}
		return null;
	}
}
