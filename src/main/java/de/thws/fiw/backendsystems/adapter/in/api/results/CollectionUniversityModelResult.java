package de.thws.fiw.backendsystems.adapter.in.api.results;

import de.thws.fiw.backendsystems.adapter.in.api.models.UniversityModel;

import java.util.List;

public class CollectionUniversityModelResult extends CollectionModelResult<UniversityModel>
{
	public CollectionUniversityModelResult( )
	{
	}

	public CollectionUniversityModelResult( List<UniversityModel> result )
	{
		super( result );
	}
}
