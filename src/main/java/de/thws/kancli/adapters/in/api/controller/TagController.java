package de.thws.kancli.adapters.in.api.controller;

import de.thws.kancli.adapters.in.api.LinkBuilder;
import de.thws.kancli.adapters.in.api.dto.*;
import de.thws.kancli.adapters.in.api.mappers.TagDTOMapper;
import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.tag.CreateTag;
import de.thws.kancli.application.port.in.tag.DeleteTag;
import de.thws.kancli.application.port.in.tag.GetAllTags;
import de.thws.kancli.application.port.in.tag.GetTag;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path(APIPath.Path.BASE + APIPath.Path.TAG)
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TagController {

	private final static String API_PATH = APIPath.Path.BASE + APIPath.Path.TAG;

	@Inject
	CreateTag createTag;

	@Inject
	GetTag getTag;

	@Inject
	GetAllTags getAllTags;

	@Inject
	DeleteTag deleteTag;

	@Inject
	TagDTOMapper mapper;

	@Context
	UriInfo uriInfo;

	@GET
	public Response listTags(
			@QueryParam("filter") String filter,
			@QueryParam("page") @DefaultValue("0") int page,
			@QueryParam("size") @DefaultValue("20") int size
	) {
		PageRequest pageRequest = PageRequest.of(page, size);
		GetAllTags.GetAllTagsQuery query = new GetAllTags.GetAllTagsQuery(filter, pageRequest);

		Page<Tag> tagPage = getAllTags.execute(query);

		LinkBuilder linkBuilder = new LinkBuilder(uriInfo);
		Map<String, String> queryParams = new HashMap<>();
		if (filter != null && !filter.isBlank()) {
			queryParams.put("filter", filter);
		}

		var links = linkBuilder.paginationLinks(
				API_PATH,
				tagPage,
				queryParams
		);

		links.add(new Link(
				"create",
				linkBuilder.buildUri(API_PATH),
				Method.POST,
				"Create Tag"
		));

		var mappedContent = tagPage.content().stream()
				.map(mapper::toDTO)
				.toList();

		PagedResponse<TagData> response = PagedResponse.from(tagPage, mappedContent);
		String linkHeader = LinkBuilder.toLinkHeader(links);

		return Response.ok(response).header("Link", linkHeader).build();
	}

	@POST
	public Response createTag(@Valid CreateTagRequest request) {
		Result<Tag> result = createTag.execute(request.name());

		return switch (result) {
			case Result.Success<Tag> success -> {
				TagData tagData = mapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<TagData> response = new HypermediaResponse<>(tagData);
				List<Link> links = buildTagLinks(linkBuilder, tagData.id());
				String linkHeader = LinkBuilder.toLinkHeader(links);

				URI location = URI.create(linkBuilder.buildUri(
						API_PATH + "/{id}",
						tagData.id()
				));

				yield Response.created(location).entity(response).header("Link", linkHeader).build();
			}
			case Result.Failure<Tag> failure -> Response
					.status(ApiEntry.mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	@GET
	@Path("/{id}")
	public Response getTagById(@PathParam("id") Long id) {
		TagId tagId = TagId.of(id);
		return handleResult(getTag.execute(tagId));
	}

	@DELETE
	@Path("/{id}")
	public Response deleteTag(@PathParam("id") Long id) {
		TagId tagId = TagId.of(id);
		Result<Void> result = deleteTag.execute(tagId);

		return switch (result) {
			case Result.Success<Void> ignored -> Response.noContent().build();
			case Result.Failure<Void> failure -> Response
					.status(ApiEntry.mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private Response handleResult(Result<Tag> result) {
		return switch (result) {
			case Result.Success<Tag> success -> {
				TagData tagData = mapper.toDTO(success.value());
				LinkBuilder linkBuilder = new LinkBuilder(uriInfo);

				HypermediaResponse<TagData> response = new HypermediaResponse<>(tagData);
				List<Link> links = buildTagLinks(linkBuilder, tagData.id());
				String linkHeader = LinkBuilder.toLinkHeader(links);

				yield Response.ok(response).header("Link", linkHeader).build();
			}
			case Result.Failure<Tag> failure -> Response
					.status(ApiEntry.mapErrorToStatus(failure.errorCode()))
					.entity(Map.of("error", failure.message()))
					.build();
		};
	}

	private List<Link> buildTagLinks(LinkBuilder linkBuilder, Long tagId) {
		String path_id = API_PATH + "/{id}";
		return List.of(
				new Link("self", linkBuilder.buildUri(path_id, tagId), Method.GET, "Self"),
				new Link("delete", linkBuilder.buildUri(path_id, tagId), Method.DELETE, "Delete Tag"),
				new Link("collection", linkBuilder.buildUri(API_PATH), Method.GET, "Tag List")
		);
	}
}
