package de.thws.kancli.adapters.in.api.controllers;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class ApiEntry {

	@GET
	public HypermediaResponse<Void> getEntryPoint(@Context UriInfo uriInfo) {
		LinkBuilder lb = new LinkBuilder(uriInfo);

		HypermediaResponse<Void> response = new HypermediaResponse<>();
		response.setLinks(List.of(
				new Link("self", lb.buildUri("/api"), Method.GET),
				new Link("users", lb.buildUri("/api/users"), Method.GET, "List all users"),
				new Link("create-user", lb.buildUri("/api/users"), Method.POST, "Create a new user"),
				new Link("projects", lb.buildUri("/api/projects"), Method.GET, "List all projects"),
				new Link("create-project", lb.buildUri("/api/projects"), Method.POST, "Create a new project"),
				new Link("tasks", lb.buildUri("/api/tasks"), Method.GET, "List all tasks"),
				new Link("create-task", lb.buildUri("/api/tasks"), Method.POST, "Create a new task"),
				new Link("tags", lb.buildUri("/api/tags"), Method.GET, "List all tags"),
				new Link("create-tag", lb.buildUri("/api/tags"), Method.POST, "Create a new tag")
		));

		return response;
	}
}
