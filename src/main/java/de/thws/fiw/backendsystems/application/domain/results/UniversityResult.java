package de.thws.fiw.backendsystems.application.domain.results;

import de.thws.fiw.backendsystems.application.domain.models.University;

public class UniversityResult extends SingleModelResult<University>
{
	public UniversityResult( )
	{
	}

	public UniversityResult( University result )
	{
		super( result );
	}
}
