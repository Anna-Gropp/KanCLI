package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.APIPath;
import de.thws.kancli.adapters.in.api.dto.HypermediaResponse;
import de.thws.kancli.adapters.in.api.dto.Link;
import de.thws.kancli.adapters.in.api.dto.Method;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class ApiEntry {
	public static int mapErrorToStatus(String errorCode) {
		return switch (errorCode) {
			case "NOT_FOUND" -> Response.Status.NOT_FOUND.getStatusCode();
			case "ALREADY_EXISTS", "CONFLICT" -> Response.Status.CONFLICT.getStatusCode();
			case "VALIDATION_ERROR" -> Response.Status.BAD_REQUEST.getStatusCode();
			default -> Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
		};
	}

	@GET
	public Response getEntryPoint(@Context UriInfo uriInfo) {
		LinkBuilder lb = new LinkBuilder(uriInfo);

		HypermediaResponse<Void> response = new HypermediaResponse<>();

		List<Link> links = List.of(
				new Link("self", lb.buildUri(APIPath.BASE), Method.GET, "self"),
				new Link("users", lb.buildUri(APIPath.BASE, APIPath.USER), Method.GET, "List all users"),
				new Link("create-user", lb.buildUri(APIPath.BASE, APIPath.USER), Method.POST, "Create a new user"),
				new Link("projects", lb.buildUri(APIPath.BASE, APIPath.PROJECT), Method.GET, "List all projects"),
				new Link("create-project", lb.buildUri(APIPath.BASE, APIPath.PROJECT), Method.POST, "Create a new project"),
				new Link("tasks", lb.buildUri(APIPath.BASE, APIPath.TASK), Method.GET, "List all tasks"),
				new Link("create-task", lb.buildUri(APIPath.BASE, APIPath.TASK), Method.POST, "Create a new task"),
				new Link("tags", lb.buildUri(APIPath.BASE, APIPath.TAG), Method.GET, "List all tags"),
				new Link("create-tag", lb.buildUri(APIPath.BASE, APIPath.TAG), Method.POST, "Create a new tag")
		);

		String linkHeader = LinkBuilder.toLinkHeader(links);
		return Response.ok(response).header("Link", linkHeader).build();
	}
}
