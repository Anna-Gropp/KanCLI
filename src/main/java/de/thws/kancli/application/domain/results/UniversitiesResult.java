package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.University;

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
