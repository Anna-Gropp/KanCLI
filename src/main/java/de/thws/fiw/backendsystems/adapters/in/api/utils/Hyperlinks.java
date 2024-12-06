/*
 * Copyright 2019 University of Applied Sciences Würzburg-Schweinfurt, Germany
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package de.thws.fiw.backendsystems.adapters.in.api.utils;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

import java.net.URI;

/**
 * The Hyperlinks class provides the required functionality to create hyperlinks according to the specifications of
 * the REST architecture
 */
public class Hyperlinks
{
	/**
	 * Creates hyperlinks as specified in the specifications of the REST architecture and adds them to the response as
	 * headers
	 *
	 * @param uriInfo         the {@link UriInfo} to derive the required path information from
	 * @param responseBuilder the {@link Response.ResponseBuilder} to add the created hyperlink to as a header
	 * @param mediaType       {@link String} the media type in which the data will be sent when this link is requested
	 * @param relationType    {@link String} describes what the hyperlink stands for
	 * @param path            {@link String} the relative path to use it to build the href for the hyperlink
	 * @param params          an ellipsis of {@link Object} to be built to the href part of the hyperlink
	 */
	public static void addLink( final UriInfo uriInfo,
		final Response.ResponseBuilder responseBuilder,
		final String path,
		final String relationType,
		final String mediaType,
		final Object... params )
	{
		final UriBuilder builder = uriInfo.getAbsolutePathBuilder( );
		builder.replacePath( beforeQuestionMark( path ) );
		builder.replaceQuery( afterQuestionMark( path ) );
		String uriTemplate = builder.toTemplate( );

		for ( final Object p : params )
		{
			uriTemplate = replaceFirstTemplate( uriTemplate, p );
		}

		responseBuilder.header( "Link", linkHeader( uriTemplate, relationType, mediaType ) );
	}

	private static String beforeQuestionMark( final String path )
	{
		if ( path.contains( "?" ) )
		{
			return path.substring( 0, path.indexOf( "?" ) );
		}
		else
		{
			return path;
		}
	}

	private static String afterQuestionMark( final String path )
	{
		if ( path.contains( "?" ) )
		{
			return path.substring( path.indexOf( "?" ) + 1 );
		}
		else
		{
			return "";
		}
	}

	public static String replaceFirstTemplate( final String uri, final Object value )
	{
		return uri.replaceFirst( "\\{id\\}", value.toString( ) );
	}

	public static String linkHeader( final String uri, final String rel, final String mediaType )
	{
		final StringBuilder sb = new StringBuilder( );
		sb.append( '<' ).append( uri ).append( ">;" );
		sb.append( "rel" ).append( "=\"" ).append( rel ).append( "\"" );
		if ( mediaType != null && !mediaType.isEmpty( ) )
		{
			sb.append( ";" );
			sb.append( "type" ).append( "=\"" ).append( mediaType ).append( "\"" );
		}

		return sb.toString( );
	}

	/**
	 * Creates hyperlinks as specified in the specifications of the REST architecture and adds them to the response as
	 * headers
	 *
	 * @param uri             the {@link URI} to derive the required path information from
	 * @param responseBuilder the {@link Response.ResponseBuilder} to add the created hyperlink to as a header
	 * @param mediaType       {@link String} the media type in which the data will be sent when this link is requested
	 * @param relType         {@link String} describes what the hyperlink stands for
	 */
	public static void addLink( final Response.ResponseBuilder responseBuilder,
		final URI uri,
		final String relType,
		final String mediaType )
	{
		responseBuilder.header( "Link", linkHeader( uri.toASCIIString( ), relType, mediaType ) );
	}
}
