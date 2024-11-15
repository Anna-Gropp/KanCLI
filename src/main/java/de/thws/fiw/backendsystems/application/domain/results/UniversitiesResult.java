package de.thws.fiw.backendsystems.application.domain.results;

import de.thws.fiw.backendsystems.application.domain.models.University;

import java.util.List;

public class UniversitiesResult extends CollectionModelResult<University>
{
	public UniversitiesResult( )
	{
	}

	public UniversitiesResult( List<University> result )
	{
		super( result );
	}
}
