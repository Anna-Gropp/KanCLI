package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import de.thws.kancli.adapters.in.api.mappers.TagDTOMapper;
import de.thws.kancli.adapters.in.api.mappers.TaskDTOMapper;
import de.thws.kancli.application.domain.models.*;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.tag.AddTagToTask;
import de.thws.kancli.application.port.in.tag.GetTaskTags;
import de.thws.kancli.application.port.in.tag.RemoveTagFromTask;
import de.thws.kancli.application.port.in.task.*;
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

@Path(APIPath.Path.BASE + APIPath.Path.TASK)
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TaskController {

	private final static String API_PATH = APIPath.Path.BASE + APIPath.Path.TASK;

	@Inject
	CreateTask createTask;

	@Inject
	GetTask getTask;

	@Inject
	GetAllTasks getAllTasks;

	@Inject
	UpdateTask updateTask;

	@Inject
	DeleteTask deleteTask;

	@Inject
	MoveTaskState moveTaskState;

	@Inject
	GetTaskTags getTaskTags;

	@Inject
	AddTagToTask addTagToTask;

	@Inject
	RemoveTagFromTask removeTagFromTask;

	@Inject
	TaskDTOMapper taskMapper;

	@Inject
	TagDTOMapper tagMapper;

	@Context
	UriInfo uriInfo;

	@GET
	public Response listTasks(
			@QueryParam("state") String state,
			@QueryParam("category") String category,
			@QueryParam("projectId") Long projectId,
			@QueryParam("assignedUserId") Long assignedUserId,
			@QueryParam("page") @DefaultValue("0") int page,
			@QueryParam("size") @DefaultValue("20") int size
	) {
		PageRequest pageRequest = PageRequest.of(page, size);

		TaskState taskState = null;
		if (state != null && !state.isBlank()) {
			try {
				taskState = TaskState.valueOf(state.toUpperCase());
			} catch (IllegalArgumentException e) {
				return Response.status(Status.BAD_REQUEST)
						.entity(Map.of("error", "Invalid state: " + state))
						.build();
			}
		}

		TaskCategory taskCategory = null;
		if (category != null && !category.isBlank()) {
			try {
				taskCategory = TaskCategory.valueOf(category.toUpperCase());
			} catch (IllegalArgumentException e) {
				return Response.status(Status.BAD_REQUEST)
						.entity(Map.of("error", "Invalid category: " + category))
						.build();
			}
		}

		ProjectId projectIdObj = projectId != null ? ProjectId.of(projectId) : null;
		UserId assignedUserIdObj = assignedUserId != null ? UserId.of(assignedUserId) : null;

		GetAllTasks.GetTasksQuery query = new GetAllTasks.GetTasksQuery(
				projectIdObj,
				assignedUserIdObj,
				taskState,
				taskCategory,
				pageRequest
		);

		Page<Task> taskPage = getAllTasks.execute(query);

		LinkBuilder linkBuilder = new LinkBuilder(uriInfo);
		Map<String, String> queryParams = new HashMap<>();
		if (state != null && !state.isBlank()) {
			queryParams.put("state", state);
		}
		if (category != null && !category.isBlank()) {
			queryParams.put("category", category);
		}
		if (projectId != null) {
			queryParams.put("projectId", projectId.toString());
		}
		if (assignedUserId != null) {
			queryParams.put("assignedUserId", assignedUserId.toString());
		}

		var links = linkBuilder.paginationLinks(
				API_PATH,
				taskPage,
				queryParams
		);

		links.add(new Link(
				"create",
				linkBuilder.buildUri(API_PATH),
				Method.POST,
				"Create Task"
		));

		var mappedContent = taskPage.content().stream()
				.map(taskMapper::toDTO)
				.toList();

		PagedResponse<TaskData> response = PagedResponse.from(taskPage, mappedContent, links);

		return Response.ok(response).build();
	}

	@POST
	public Response createTask(@Valid CreateTaskRequest request) {
		TaskCategory taskCategory;
		try {
			taskCategory = TaskCategory.valueOf(request.category().toUpperCase());
		} catch (IllegalArgumentException e) {
			return Response.status(Status.BAD_REQUEST)
					.entity(Map.of("error", "Invalid category: " + request.category()))
					.build();
		}

		ProjectId projectId = ProjectId.of(request.projectId());
		UserId assignedUserId = request.assignedUserId() != null
				? UserId.of(request.assignedUserId())
				: null;

		CreateTask.CreateTaskCommand command = new CreateTask.CreateTaskCommand(
				request.title(),
				request.description(),
				taskCategory,
				projectId,
				assignedUserId
		);

		Result<Task> result = createTask.execute(command);

		return switch (result) {
			case Result.Success<Task> success -> {
				TaskData taskData = taskMapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<TaskData> response = new HypermediaResponse<>(taskData);
				addTaskLinks(linkBuilder, response, taskData.id(), taskData.projectId());

				URI location = URI.create(linkBuilder.buildUri(
						APIPath.Path.BASE + APIPath.Path.TASK + "/{id}",
						taskData.id()
				));

				yield Response.created(location).entity(response).build();
			}
			case Result.Failure<Task> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@GET
	@Path("/{id}")
	public Response getTaskById(@PathParam("id") Long id) {
		TaskId taskId = TaskId.of(id);
		return handleTaskResult(getTask.execute(taskId));
	}

	@PUT
	@Path("/{id}")
	public Response updateTask(@PathParam("id") Long id, @Valid UpdateTaskRequest request) {
		TaskId taskId = TaskId.of(id);

		TaskCategory taskCategory;
		try {
			taskCategory = TaskCategory.valueOf(request.category().toUpperCase());
		} catch (IllegalArgumentException e) {
			return Response.status(Status.BAD_REQUEST)
					.entity(Map.of("error", "Invalid category: " + request.category()))
					.build();
		}

		UpdateTask.UpdateTaskCommand command = new UpdateTask.UpdateTaskCommand(
				taskId,
				request.title(),
				request.description(),
				taskCategory
		);

		return handleTaskResult(updateTask.execute(command));
	}

	@DELETE
	@Path("/{id}")
	public Response deleteTask(@PathParam("id") Long id) {
		TaskId taskId = TaskId.of(id);
		Result<Void> result = deleteTask.execute(taskId);

		return switch (result) {
			case Result.Success<Void> ignored -> Response.noContent().build();
			case Result.Failure<Void> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@PATCH
	@Path("/{id}/state")
	public Response updateTaskState(@PathParam("id") Long id, @Valid UpdateTaskStateRequest request) {
		TaskId taskId = TaskId.of(id);

		TaskState newState;
		try {
			newState = TaskState.valueOf(request.state().toUpperCase());
		} catch (IllegalArgumentException e) {
			return Response.status(Status.BAD_REQUEST)
					.entity(Map.of("error", "Invalid state: " + request.state()))
					.build();
		}

		MoveTaskState.MoveTaskStateCommand command = new MoveTaskState.MoveTaskStateCommand(
				taskId,
				newState
		);

		return handleTaskResult(moveTaskState.execute(command));
	}

	@GET
	@Path("/{id}/tags")
	public Response getTaskTags(@PathParam("id") Long id) {
		TaskId taskId = TaskId.of(id);
		Result<List<Tag>> result = getTaskTags.execute(taskId);

		return switch (result) {
			case Result.Success<List<Tag>> success -> {
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				List<HypermediaResponse<TagData>> tagResponses = success.value().stream()
						.map(tag -> {
							TagData tagData = tagMapper.toDTO(tag);
							HypermediaResponse<TagData> tagResponse = new HypermediaResponse<>(tagData);

							tagResponse.addLink(
									"self",
									linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.TAG + "/{id}", tagData.id()),
									Method.GET,
									"Self"
							);

							tagResponse.addLink(
									"remove",
									linkBuilder.buildUri(API_PATH + "/{taskId}/tags/{tagId}", id, tagData.id()),
									Method.DELETE,
									"Remove from Task"
							);

							tagResponse.addLink(
									"tag",
									linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.TAG + "/{id}", tagData.id()),
									Method.GET,
									"Tag Details"
							);

							return tagResponse;
						})
						.toList();

				HypermediaResponse<List<HypermediaResponse<TagData>>> response = new HypermediaResponse<>(tagResponses);

				response.addLink(
						"self",
						linkBuilder.buildUri(API_PATH + "/{id}/tags", id),
						Method.GET,
						"Self"
				);

				response.addLink(
						"add-tag",
						linkBuilder.buildUri(API_PATH + "/{id}/tags", id),
						Method.POST,
						"Add Tag to Task"
				);

				response.addLink(
						"task",
						linkBuilder.buildUri(API_PATH + "/{id}", id),
						Method.GET,
						"Task Details"
				);

				yield Response.ok(response).build();
			}
			case Result.Failure<List<Tag>> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@POST
	@Path("/{id}/tags")
	public Response addTagToTask(@PathParam("id") Long id, @Valid AddTagToTaskRequest request) {
		TaskId taskId = TaskId.of(id);
		TagId tagId = TagId.of(request.tagId());

		AddTagToTask.AddTagCommand command = new AddTagToTask.AddTagCommand(
				taskId,
				tagId
		);

		Result<Task> result = addTagToTask.execute(command);

		return switch (result) {
			case Result.Success<Task> success -> {
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				Map<String, Object> responseData = Map.of(
						"taskId", id,
						"tagId", request.tagId()
				);

				HypermediaResponse<Map<String, Object>> response = new HypermediaResponse<>(responseData);

				response.addLink(
						"self",
						linkBuilder.buildUri(API_PATH + "/{taskId}/tags/{tagId}", id, request.tagId()),
						Method.GET,
						"Self"
				);

				response.addLink(
						"tag",
						linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.TAG + "/{id}", request.tagId()),
						Method.GET,
						"Tag Details"
				);

				response.addLink(
						"task",
						linkBuilder.buildUri(API_PATH + "/{id}", id),
						Method.GET,
						"Task Details"
				);

				yield Response.status(Status.CREATED).entity(response).build();
			}
			case Result.Failure<Task> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@DELETE
	@Path("/{id}/tags/{tagId}")
	public Response removeTagFromTask(@PathParam("id") Long id, @PathParam("tagId") Long tagId) {
		TaskId taskIdObj = TaskId.of(id);
		TagId tagIdObj = TagId.of(tagId);

		Result<Task> result = removeTagFromTask.execute(taskIdObj, tagIdObj);

		return switch (result) {
			case Result.Success<Task> ignored -> Response.noContent().build();
			case Result.Failure<Task> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private Response handleTaskResult(Result<Task> result) {
		return switch (result) {
			case Result.Success<Task> success -> {
				TaskData taskData = taskMapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<TaskData> response = new HypermediaResponse<>(taskData);
				addTaskLinks(linkBuilder, response, taskData.id(), taskData.projectId());

				yield Response.ok(response).build();
			}
			case Result.Failure<Task> failure -> Response
					.status(mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private void addTaskLinks(LinkBuilder linkBuilder, HypermediaResponse<TaskData> response, Long taskId, Long projectId) {
		String path_id = API_PATH + "/{id}";

		response.addLink(
				"self",
				linkBuilder.buildUri(path_id, taskId),
				Method.GET,
				"Self"
		);

		response.addLink(
				"update",
				linkBuilder.buildUri(path_id, taskId),
				Method.PUT,
				"Update Task"
		);

		response.addLink(
				"delete",
				linkBuilder.buildUri(path_id, taskId),
				Method.DELETE,
				"Delete Task"
		);

		response.addLink(
				"update-state",
				linkBuilder.buildUri(API_PATH + "/{id}/state", taskId),
				Method.PATCH,
				"Update Task State"
		);

		response.addLink(
				"tags",
				linkBuilder.buildUri(API_PATH + "/{id}/tags", taskId),
				Method.GET,
				"Task Tags"
		);

		response.addLink(
				"add-tag",
				linkBuilder.buildUri(API_PATH + "/{id}/tags", taskId),
				Method.POST,
				"Add Tag to Task"
		);

		response.addLink(
				"collection",
				linkBuilder.buildUri(API_PATH),
				Method.GET,
				"Task List"
		);

		response.addLink(
				"project",
				linkBuilder.buildUri(APIPath.Path.BASE + APIPath.Path.PROJECT + "/{id}", projectId),
				Method.GET,
				"Project Details"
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
