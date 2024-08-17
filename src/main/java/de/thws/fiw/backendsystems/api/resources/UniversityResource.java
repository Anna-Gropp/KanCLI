package de.thws.fiw.backendsystems.api.resources;

import de.thws.fiw.backendsystems.api.models.UniversityModel;
import de.thws.fiw.backendsystems.services.UniversityCourseService;
import de.thws.fiw.backendsystems.services.UniversityService;
import io.netty.handler.codec.http.HttpResponseStatus;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("universities")
public class UniversityResource {

    @Inject
    UniversityService universityService;

    @Inject
    UniversityCourseService universityCourseService;

    @Inject
    UriInfo uriInfo;

    @GET
    @Produces({"application/xml", "application/json"})
    public Response getAllUniversities(
            @DefaultValue ("") @QueryParam("q") String query,
            @DefaultValue("0") @QueryParam("offset") long offset,
            @DefaultValue("20") @QueryParam("size") long size
    ) {
        var data = universityService.getAllUniversities( query, offset, size );
        var link = uriInfo.getBaseUriBuilder().path(UniversityResource.class).build();
        data.forEach( universityModel -> universityModel.getSelfLink().setHref(link.toString() + "/" + universityModel.getId()));
        return Response.ok(data).header("Link", "<" + link.toString() + "?offset={OFFSET}" + ">; rel=\"self\"").build();
    }

    @Path("{id}")
    @GET
    public Response getById( @PathParam("id") long id ) {
        return Response.ok(universityService.getUniversityById(id)).build();
    }

    @POST
    @Consumes({"application/xml", "application/json"})
    public Response createUniversity( UniversityModel model ) {
        this.universityService.createUniversity(model);
        return Response.status(HttpResponseStatus.CREATED.code()).build();
    }

    @PUT
    @Path("{id}")
    @Consumes({"application/xml", "application/json"})
    public Response updateUniversity( @PathParam("id") long id, UniversityModel model ) {
        this.universityService.updateUniversity(id, model);
        return Response.ok().build();
    }

    @DELETE
    @Path("{id}")
    public Response deleteUniversity( @PathParam("id") long id ) {
        this.universityService.deleteUniversity(id);
        return Response.ok().build();
    }

    @GET
    @Path("{id}/courses")
    public Response getCourses( @PathParam("id") long id ) {
        return Response.ok(this.universityCourseService.getAllCourses(id, 0, Long.MAX_VALUE )).build();
    }
}
