package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.University;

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
