package de.thws.fiw.backendsystems.adapter.out.persistence.inmemory;

import de.thws.fiw.backendsystems.application.port.out.PersistUniversityPort;
import de.thws.fiw.backendsystems.application.port.out.ReadUniversityByIdPort;
import de.thws.fiw.backendsystems.domain.University;
import de.thws.fiw.backendsystems.domain.UniversityId;
import de.thws.fiw.backendsystems.domain.UniversityResult;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PersistenceInMemoryAdapter implements PersistUniversityPort, ReadUniversityByIdPort
{
	private UniversityInMemoryStorage storage;

	public PersistenceInMemoryAdapter( )
	{
		this.storage = new UniversityInMemoryStorage();
	}

	@Override public void persistUniversity( University university )
	{
		final var entity = toEntity( university );
		this.storage.create( entity );
		university.getId().setId( entity.getId() );
	}

	@Override public UniversityResult readUniversityById( UniversityId id )
	{
		final var entity = this.storage.readById( id.getId() );

		if( entity.isEmpty() )
		{
			return new UniversityResult();
		}
		else
		{
			final var university = toDomainModel( entity.getResult( ) );
			final var returnValue = new UniversityResult( university );
			return returnValue;
		}
	}

	private UniversityEntity toEntity( University university )
	{
		final var returnValue = new UniversityEntity();

		returnValue.setId( university.getId().getId() );
		returnValue.setUniversityName( university.getUniversityName() );
		returnValue.setUniversityCity( university.getUniversityCity() );
		returnValue.setUniversityCountry( university.getUniversityCountry() );

		return returnValue;
	}

	private University toDomainModel( UniversityEntity university )
	{
		final var returnValue = new University();

		returnValue.getId().setId( university.getId() );
		returnValue.setUniversityName( university.getUniversityName() );
		returnValue.setUniversityCity( university.getUniversityCity() );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}
}
