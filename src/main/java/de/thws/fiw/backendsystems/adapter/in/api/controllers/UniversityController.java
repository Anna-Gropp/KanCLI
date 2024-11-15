package de.thws.fiw.backendsystems.adapter.in.api.controllers;

import de.thws.fiw.backendsystems.adapter.in.api.adapter.UniversityServiceAdapter;
import de.thws.fiw.backendsystems.adapter.in.api.models.AbstractModel;
import de.thws.fiw.backendsystems.adapter.in.api.models.UniversityModel;
import io.netty.handler.codec.http.HttpResponseStatus;
import jakarta.inject.Inject;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import java.util.List;

@Path( "universities" )
public class UniversityController
{
	@Inject
	private UniversityServiceAdapter universityServiceAdapter;

	@Inject
	private Validator validator;

	@Context
	private UriInfo uriInfo;

	@Context
	private HttpHeaders httpHeaders;

	@GET
	@Produces( { "application/xml", "application/json" } )
	public Response getAllUniversities(
		@DefaultValue( "" ) @QueryParam( "q" ) String query,
		@DefaultValue( "0" ) @QueryParam( "offset" ) long offset,
		@DefaultValue( "20" ) @QueryParam( "size" ) long size
	)
	{
		final var result = this.universityServiceAdapter.getAllUniversities( );

		if( result.hasError() )
		{
			return Response.status( HttpResponseStatus.INTERNAL_SERVER_ERROR.code( ) ).build();
		}
		else
		{
			final var resultList = result.getResult();
			defineSelfLinks( resultList );
			return Response.status( HttpResponseStatus.OK.code( ) ).entity( resultList ).build();
		}
	}

	@Path( "{id}" )
	@GET
	@Produces( { "application/xml", "application/json" } )
	public Response getById( @Positive @PathParam( "id" ) long id )
	{
		final var result = this.universityServiceAdapter.getUniversityById( id );

		if( result.hasError() )
		{
			return Response.status( HttpResponseStatus.INTERNAL_SERVER_ERROR.code( ) ).build( );
		}
		else if ( result.isEmpty( ) )
		{
			return Response.status( HttpResponseStatus.NOT_FOUND.code( ) ).build( );
		}
		else
		{
			final var response = result.getResult( );
			defineSelfLink( response );
			return Response.ok( response ).build( );
		}
	}

	@POST
	@Consumes( { "application/xml", "application/json" } )
	public Response createUniversity( UniversityModel model )
	{
		final var violations = validator.validate( model );
		if ( violations.isEmpty( ) )
		{
			final var result = this.universityServiceAdapter.createNewUniversity( model );

			if( result.hasError( ) )
			{
				return Response.status( HttpResponseStatus.INTERNAL_SERVER_ERROR.code( ) ).build( );
			}
			else
			{
				return Response.status( HttpResponseStatus.CREATED.code( ) )
							   .header( "Location", createLocationHeader( result.getResult( ) ) )
							   .build( );
			}
		}
		else
		{
			return Response.status( 400 ).entity( "" ).build( );
		}
	}

	@PUT
	@Path( "{id}" )
	@Consumes( { "application/xml", "application/json" } )
	public Response updateUniversity( @Positive @PathParam( "id" ) long id, UniversityModel model )
	{
		final var violations = validator.validate( model );
		if ( violations.isEmpty( ) )
		{
			final var result = this.universityServiceAdapter.updateUniversity( model );

			if( result.hasError( ) )
			{
				return Response.status( HttpResponseStatus.INTERNAL_SERVER_ERROR.code( ) ).build( );
			}
			else
			{
				return Response.status( HttpResponseStatus.NO_CONTENT.code( ) ).build( );
			}
		}
		else
		{
			return Response.status( 400 ).entity( "" ).build( );
		}
	}

	@DELETE
	@Path( "{id}" )
	public Response deleteUniversity( @Positive @PathParam( "id" ) long id )
	{
		final var result = this.universityServiceAdapter.deleteUniversity( id );
		return Response.status( HttpResponseStatus.NO_CONTENT.code( ) ).build();
	}

	private String createLocationHeader( AbstractModel model )
	{
		return uriInfo.getRequestUriBuilder( ).path( Long.toString( model.getId( ) ) ).build( ).toString( );
	}

	private void defineSelfLinks( List<? extends AbstractModel> models )
	{
		models.forEach( this::defineSelfLink );
	}

	private void defineSelfLink( AbstractModel model )
	{
		final var currentUri = uriInfo.getAbsolutePath();
		final var path = currentUri.getPath();
		final var newPath = path.replaceFirst("/\\d*$", "");
		final var newUri = UriBuilder.fromUri(currentUri)
							   .replacePath(newPath + "/" + model.getId() )
							   .build();

		model.getSelfLink( ).setHref( newUri.toASCIIString() );
		model.getSelfLink( ).setRel( "self" );
		model.getSelfLink( ).setType( httpHeaders.getHeaderString( "Accept" ) );
	}
}
