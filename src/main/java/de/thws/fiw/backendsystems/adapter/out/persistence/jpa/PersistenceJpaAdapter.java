package de.thws.fiw.backendsystems.adapter.out.persistence.jpa;

import de.thws.fiw.backendsystems.application.port.out.PersistUniversityPort;
import de.thws.fiw.backendsystems.application.port.out.ReadUniversityByIdPort;
import de.thws.fiw.backendsystems.domain.University;
import de.thws.fiw.backendsystems.domain.UniversityId;
import de.thws.fiw.backendsystems.domain.UniversityResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PersistenceJpaAdapter implements PersistUniversityPort, ReadUniversityByIdPort
{
	@Inject
	EntityManager entityManager;

	@Transactional
	@Override public void persistUniversity( University university )
	{
		final var databaseModel = toEntity( university );
		this.entityManager.persist( databaseModel);
	}

	@Override public UniversityResult readUniversityById( UniversityId id )
	{
		try
		{
			final var dbResult = this.entityManager.find( UniversityJpaEntity.class, id.getId() );

			if ( dbResult == null )
			{
				return new UniversityResult( );
			}

			final var domainResult = toDomainModel( dbResult );
			return new UniversityResult( domainResult );
		}
		catch ( IllegalArgumentException e )
		{
			e.printStackTrace();
			return new UniversityResult( );
		}
	}

	private UniversityJpaEntity toEntity( University university )
	{
		final var returnValue = new UniversityJpaEntity( );

		returnValue.setId( university.getId( ).getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

	private University toDomainModel( UniversityJpaEntity university )
	{
		final var returnValue = new University( );

		returnValue.getId( ).setId( university.getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

}
