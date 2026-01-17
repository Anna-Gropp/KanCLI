package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import de.thws.kancli.adapters.in.api.mappers.UserDTOMapper;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.service.PasswordService;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.user.*;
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
import java.util.Map;

@Path(APIPath.Path.BASE + APIPath.Path.USER)
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserController {

	private final static String API_PATH = APIPath.Path.BASE + APIPath.Path.USER;

	@Inject
	CreateUser createUser;

	@Inject
	GetUser getUser;

	@Inject
	GetAllUsers getAllUsers;

	@Inject
	UpdateUser updateUser;

	@Inject
	DeleteUser deleteUser;

	@Inject
	UserDTOMapper mapper;

	@Context
	UriInfo uriInfo;

	@GET
	public Response listUsers(
			@QueryParam("filter") String filter,
			@QueryParam("page") @DefaultValue("0") int page,
			@QueryParam("size") @DefaultValue("20") int size
	) {
		PageRequest pageRequest = PageRequest.of(page, size);
		GetAllUsers.GetAllUsersQuery query = new GetAllUsers.GetAllUsersQuery(filter, pageRequest);

		Page<User> userPage = getAllUsers.execute(query);

		LinkBuilder linkBuilder = new LinkBuilder(uriInfo);
		Map<String, String> queryParams = new HashMap<>();
		if (filter != null && !filter.isBlank()) {
			queryParams.put("filter", filter);
		}

		var links = linkBuilder.paginationLinks(
				API_PATH,
				userPage,
				queryParams
		);

		links.add(new Link(
				"create",
				linkBuilder.buildUri(API_PATH),
				Method.POST,
				"Create User"
		));

		var mappedContent = userPage.content().stream()
				.map(mapper::toDTO)
				.toList();

		PagedResponse<UserData> response = PagedResponse.from(userPage, mappedContent, links);

		return Response.ok(response).build();
	}

	@POST
	public Response createUser(@Valid CreateUserRequest request) {
		String passwordHash = PasswordService.hash(request.password());

		CreateUser.CreateUserCommand command = new CreateUser.CreateUserCommand(
				request.username(),
				request.email(),
				passwordHash
		);

		Result<User> result = createUser.execute(command);

		return switch (result) {
			case Result.Success<User> success -> {
				UserData userData = mapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<UserData> response = new HypermediaResponse<>(userData);
				addUserLinks(linkBuilder, response, userData.id());

				URI location = URI.create(linkBuilder.buildUri(
						APIPath.Path.BASE + APIPath.Path.USER + "/{id}",
						userData.id()
				));

				yield Response.created(location).entity(response).build();
			}
			case Result.Failure<User> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@GET
	@Path("/{id}")
	public Response getUserById(@PathParam("id") Long id) {
		UserId userId = UserId.of(id);
		return handleResult(getUser.execute(userId));
	}

	@PUT
	@Path("/{id}")
	public Response updateUser(@PathParam("id") Long id, @Valid UpdateUserRequest request) {
		UserId userId = UserId.of(id);

		String passwordHash = null;
		if (request.password() != null && !request.password().isBlank()) {
			passwordHash = PasswordService.hash(request.password());
		}

		UpdateUser.UpdateUserCommand command = new UpdateUser.UpdateUserCommand(
				userId,
				request.username(),
				request.email(),
				passwordHash
		);

		return handleResult(updateUser.execute(command));
	}

	private Response handleResult(Result<User> result) {

		return switch (result) {
			case Result.Success<User> success -> {
				UserData userData = mapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<UserData> response = new HypermediaResponse<>(userData);
				addUserLinks(linkBuilder, response, userData.id());

				yield Response.ok(response).build();
			}
			case Result.Failure<User> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@DELETE
	@Path("/{id}")
	public Response deleteUser(@PathParam("id") Long id) {
		UserId userId = UserId.of(id);
		Result<Void> result = deleteUser.execute(userId);

		return switch (result) {
			case Result.Success<Void> ignored -> Response.noContent().build();
			case Result.Failure<Void> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private void addUserLinks(LinkBuilder linkBuilder, HypermediaResponse<UserData> response, Long userId) {
		String path_id = API_PATH + "/{id}";
		response.addLink(
				"self",
				linkBuilder.buildUri(path_id, userId),
				Method.GET,
				"Self"
		);

		response.addLink(
				"update",
				linkBuilder.buildUri(path_id, userId),
				Method.PUT,
				"Update User"
		);

		response.addLink(
				"delete",
				linkBuilder.buildUri(path_id, userId),
				Method.DELETE,
				"Delete User"
		);

		response.addLink(
				"collection",
				linkBuilder.buildUri(API_PATH),
				Method.GET,
				"User List"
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
