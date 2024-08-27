package de.thws.fiw.backendsystems.adapter.out.persistence.inmemory;

public class AbstractInMemoryEntity
{
	private long id;
	private long primaryId;

	public long getId( )
	{
		return id;
	}

	public void setId( long id )
	{
		this.id = id;
	}

	public long getPrimaryId( )
	{
		return primaryId;
	}

	public void setPrimaryId( long primaryId )
	{
		this.primaryId = primaryId;
	}
}
