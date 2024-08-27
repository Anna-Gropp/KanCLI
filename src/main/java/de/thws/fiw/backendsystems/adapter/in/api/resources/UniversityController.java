package de.thws.fiw.backendsystems.adapter.in.api.resources;

import de.thws.fiw.backendsystems.adapter.in.api.models.UniversityModel;
import de.thws.fiw.backendsystems.application.UniversityService;
import de.thws.fiw.backendsystems.domain.University;
import de.thws.fiw.backendsystems.domain.UniversityId;
import io.netty.handler.codec.http.HttpResponseStatus;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.Set;

@Path( "universities" )
public class UniversityController
{
	@Inject
	UniversityService universityService;

	@Inject
	UriInfo uriInfo;

	@Inject
	Validator validator;

	@GET
	@Produces( { "application/xml", "application/json" } )
	public Response getAllUniversities(
		@DefaultValue( "" ) @QueryParam( "q" ) String query,
		@DefaultValue( "0" ) @QueryParam( "offset" ) long offset,
		@DefaultValue( "20" ) @QueryParam( "size" ) long size
	)
	{
		return null;
	}

	@Path( "{id}" )
	@GET
	public Response getById( @Positive @PathParam( "id" ) long id )
	{
		final var requestedId = new UniversityId( id );
		final var result = this.universityService.loadUniversityById( requestedId );
		if ( result.isEmpty( ) )
		{
			return Response.status( 404 ).build( );
		}
		else
		{
			final var university = toApiModel( result.getResult( ) );
			return Response.ok( university ).build( );
		}
	}

	@POST
	@Consumes( { "application/xml", "application/json" } )
	public Response createUniversity( UniversityModel model )
	{
		Set<ConstraintViolation<UniversityModel>> violations = validator.validate( model );
		if ( violations.isEmpty( ) )
		{
			final var university = toDomainModel( model );
			this.universityService.create( university );
			return Response.status( HttpResponseStatus.CREATED.code( ) ).build( );
		}
		else
		{
			return Response.status( 400 ).entity( "" ).build( );
		}
	}

	@PUT
	@Path( "{id}" )
	@Consumes( { "application/xml", "application/json" } )
	public Response updateUniversity( @PathParam( "id" ) long id, UniversityModel model )
	{
		return null;
	}

	@DELETE
	@Path( "{id}" )
	public Response deleteUniversity( @PathParam( "id" ) long id )
	{
		return null;
	}

	private UniversityModel toApiModel( University university )
	{
		final var returnValue = new UniversityModel( );

		returnValue.setId( university.getId( ).getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

	private University toDomainModel( UniversityModel universityModel )
	{
		final var returnValue = new University( );

		returnValue.getId( ).setId( universityModel.getId( ) );
		returnValue.setUniversityName( universityModel.getUniversityName( ) );
		returnValue.setUniversityCity( universityModel.getUniversityCity( ) );
		returnValue.setUniversityCountry( universityModel.getUniversityCountry( ) );

		return returnValue;
	}
}
