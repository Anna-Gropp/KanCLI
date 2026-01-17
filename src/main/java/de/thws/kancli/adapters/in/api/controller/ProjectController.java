package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import de.thws.kancli.adapters.in.api.mappers.ProjectDTOMapper;
import de.thws.kancli.adapters.in.api.mappers.UserDTOMapper;
import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.project.*;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path(APIPath.Path.BASE + APIPath.Path.PROJECT)
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProjectController {

	private final static String API_PATH = APIPath.Path.BASE + APIPath.Path.PROJECT;

	@Inject
	CreateProject createProject;

	@Inject
	GetProject getProject;

	@Inject
	GetAllProjects getAllProjects;

	@Inject
	UpdateProject updateProject;

	@Inject
	DeleteProject deleteProject;

	@Inject
	GetProjectUsers getProjectUsers;

	@Inject
	AssignUserToProject assignUserToProject;

	@Inject
	RemoveUserFromProject removeUserFromProject;

	@Inject
	ProjectDTOMapper projectMapper;

	@Inject
	UserDTOMapper userMapper;

	@Context
	UriInfo uriInfo;

	@GET
	public Response listProjects(
			@QueryParam("filter") String filter,
			@QueryParam("page") @DefaultValue("0") int page,
			@QueryParam("size") @DefaultValue("20") int size
	) {
		PageRequest pageRequest = PageRequest.of(page, size);
		GetAllProjects.GetAllProjectsQuery query = new GetAllProjects.GetAllProjectsQuery(filter, pageRequest);

		Page<Project> projectPage = getAllProjects.execute(query);

		LinkBuilder linkBuilder = new LinkBuilder(uriInfo);
		Map<String, String> queryParams = new HashMap<>();
		if (filter != null && !filter.isBlank()) {
			queryParams.put("filter", filter);
		}

		var links = linkBuilder.paginationLinks(
				API_PATH,
				projectPage,
				queryParams
		);

		links.add(new Link(
				"create",
				linkBuilder.buildUri(API_PATH),
				Method.POST,
				"Create Project"
		));

		var mappedContent = projectPage.content().stream()
				.map(projectMapper::toDTO)
				.toList();

		PagedResponse<ProjectData> response = PagedResponse.from(projectPage, mappedContent, links);

		return Response.ok(response).build();
	}

	@POST
	public Response createProject(@Valid CreateProjectRequest request) {
		List<UserId> initialUserIds = request.initialUserIds() != null
				? request.initialUserIds().stream().map(UserId::of).toList()
				: List.of();

		CreateProject.CreateProjectCommand command = new CreateProject.CreateProjectCommand(
				request.name(),
				request.description(),
				initialUserIds
		);

		Result<Project> result = createProject.execute(command);

		return switch (result) {
			case Result.Success<Project> success -> {
				ProjectData projectData = projectMapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<ProjectData> response = new HypermediaResponse<>(projectData);
				addProjectLinks(linkBuilder, response, projectData.id());

				URI location = URI.create(linkBuilder.buildUri(
						APIPath.Path.BASE + APIPath.Path.PROJECT + "/{id}",
						projectData.id()
				));

				yield Response.created(location).entity(response).build();
			}
			case Result.Failure<Project> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@GET
	@Path("/{id}")
	public Response getProjectById(@PathParam("id") Long id) {
		ProjectId projectId = ProjectId.of(id);
		return handleProjectResult(getProject.execute(projectId));
	}

	@PUT
	@Path("/{id}")
	public Response updateProject(@PathParam("id") Long id, @Valid UpdateProjectRequest request) {
		ProjectId projectId = ProjectId.of(id);

		UpdateProject.UpdateProjectCommand command = new UpdateProject.UpdateProjectCommand(
				projectId,
				request.name(),
				request.description()
		);

		return handleProjectResult(updateProject.execute(command));
	}

	@DELETE
	@Path("/{id}")
	public Response deleteProject(@PathParam("id") Long id) {
		ProjectId projectId = ProjectId.of(id);
		Result<Void> result = deleteProject.execute(projectId);

		return switch (result) {
			case Result.Success<Void> ignored -> Response.noContent().build();
			case Result.Failure<Void> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@GET
	@Path("/{id}/users")
	public Response getProjectUsers(@PathParam("id") Long id) {
		ProjectId projectId = ProjectId.of(id);
		Result<List<User>> result = getProjectUsers.execute(projectId);

		return switch (result) {
			case Result.Success<List<User>> success -> {
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				List<HypermediaResponse<UserData>> userResponses = success.value().stream()
						.map(user -> {
							UserData userData = userMapper.toDTO(user);
							HypermediaResponse<UserData> userResponse = new HypermediaResponse<>(userData);

							// Add links to each user
							userResponse.addLink(
									"self",
									linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.USER + "/{id}", userData.id()),
									Method.GET,
									"Self"
							);

							userResponse.addLink(
									"remove",
									linkBuilder.buildUri(API_PATH + "/{projectId}/users/{userId}", id, userData.id()),
									Method.DELETE,
									"Remove from Project"
							);

							userResponse.addLink(
									"user",
									linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.USER + "/{id}", userData.id()),
									Method.GET,
									"User Details"
							);

							return userResponse;
						})
						.toList();

				// Wrap the user list with collection-level links
				HypermediaResponse<List<HypermediaResponse<UserData>>> response = new HypermediaResponse<>(userResponses);

				response.addLink(
						"self",
						linkBuilder.buildUri(API_PATH + "/{id}/users", id),
						Method.GET,
						"Self"
				);

				response.addLink(
						"add-user",
						linkBuilder.buildUri(API_PATH + "/{id}/users", id),
						Method.POST,
						"Add User to Project"
				);

				response.addLink(
						"project",
						linkBuilder.buildUri(API_PATH + "/{id}", id),
						Method.GET,
						"Project Details"
				);

				yield Response.ok(response).build();
			}
			case Result.Failure<List<User>> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@POST
	@Path("/{id}/users")
	public Response addUserToProject(@PathParam("id") Long id, @Valid AddUserToProjectRequest request) {
		ProjectId projectId = ProjectId.of(id);
		UserId userId = UserId.of(request.userId());

		AssignUserToProject.AssignUserCommand command = new AssignUserToProject.AssignUserCommand(
				projectId,
				userId
		);

		Result<ProjectUser> result = assignUserToProject.execute(command);

		return switch (result) {
			case Result.Success<ProjectUser> success -> {
				// We need to fetch the actual user to return UserData
				// For now, we'll return a simple response with the assignment info
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				Map<String, Object> responseData = Map.of(
						"projectId", id,
						"userId", request.userId()
				);

				HypermediaResponse<Map<String, Object>> response = new HypermediaResponse<>(responseData);

				response.addLink(
						"self",
						linkBuilder.buildUri(API_PATH + "/{projectId}/users/{userId}", id, request.userId()),
						Method.GET,
						"Self"
				);

				response.addLink(
						"user",
						linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.USER + "/{id}", request.userId()),
						Method.GET,
						"User Details"
				);

				response.addLink(
						"project",
						linkBuilder.buildUri(API_PATH + "/{id}", id),
						Method.GET,
						"Project Details"
				);

				yield Response.status(Status.CREATED).entity(response).build();
			}
			case Result.Failure<ProjectUser> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@DELETE
	@Path("/{id}/users/{userId}")
	public Response removeUserFromProject(@PathParam("id") Long id, @PathParam("userId") Long userId) {
		ProjectId projectId = ProjectId.of(id);
		UserId userIdObj = UserId.of(userId);

		Result<Void> result = removeUserFromProject.execute(projectId, userIdObj);

		return switch (result) {
			case Result.Success<Void> ignored -> Response.noContent().build();
			case Result.Failure<Void> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private Response handleProjectResult(Result<Project> result) {
		return switch (result) {
			case Result.Success<Project> success -> {
				ProjectData projectData = projectMapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<ProjectData> response = new HypermediaResponse<>(projectData);
				addProjectLinks(linkBuilder, response, projectData.id());

				yield Response.ok(response).build();
			}
			case Result.Failure<Project> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private void addProjectLinks(LinkBuilder linkBuilder, HypermediaResponse<ProjectData> response, Long projectId) {
		String path_id = API_PATH + "/{id}";

		response.addLink(
				"self",
				linkBuilder.buildUri(path_id, projectId),
				Method.GET,
				"Self"
		);

		response.addLink(
				"update",
				linkBuilder.buildUri(path_id, projectId),
				Method.PUT,
				"Update Project"
		);

		response.addLink(
				"delete",
				linkBuilder.buildUri(path_id, projectId),
				Method.DELETE,
				"Delete Project"
		);

		response.addLink(
				"collection",
				linkBuilder.buildUri(API_PATH),
				Method.GET,
				"Project List"
		);

		response.addLink(
				"users",
				linkBuilder.buildUri(API_PATH + "/{id}/users", projectId),
				Method.GET,
				"Project Users"
		);
	}

	private int mapErrorToStatus(String errorCode) {
		return switch (errorCode) {
			case "NOT_FOUND" -> Status.NOT_FOUND.getStatusCode();
			case "ALREADY_EXISTS", "CONFLICT" -> Status.CONFLICT.getStatusCode();
			case "VALIDATION_ERROR" -> Status.BAD_REQUEST.getStatusCode();
			default -> Status.INTERNAL_SERVER_ERROR.getStatusCode();
		};
	}
}
