package de.thws.fiw.backendsystems.application.domain.models;

public class UniversityId
{
	private long id;

	public UniversityId( )
	{
	}

	public UniversityId( long id )
	{
		this.id = id;
	}

	public long getId( )
	{
		return id;
	}

	public void setId( long id )
	{
		this.id = id;
	}
}
