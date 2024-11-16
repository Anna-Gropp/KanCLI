package de.thws.fiw.backendsystems.adapters.in.api.adapter;

import de.thws.fiw.backendsystems.adapters.in.api.models.UniversityDTO;

public class UniversityResult
{
	private UniversityDTO universityDTO;

	public UniversityResult( )
	{
	}

	public UniversityResult( UniversityDTO result )
	{
		this.universityDTO = result;
	}

	public UniversityDTO getUniversityDTO( )
	{
		return universityDTO;
	}
}
