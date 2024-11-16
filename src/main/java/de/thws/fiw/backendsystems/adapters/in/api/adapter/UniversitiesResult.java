package de.thws.fiw.backendsystems.adapters.in.api.adapter;

import de.thws.fiw.backendsystems.adapters.in.api.models.UniversityDTO;

import java.util.List;

public class UniversitiesResult
{
	private List<UniversityDTO> universities;

	public UniversitiesResult( )
	{
	}

	public UniversitiesResult( List<UniversityDTO> result )
	{
		this.universities = result;
	}

	public List<UniversityDTO> getUniversityDTOs( )
	{
		return universities;
	}
}
