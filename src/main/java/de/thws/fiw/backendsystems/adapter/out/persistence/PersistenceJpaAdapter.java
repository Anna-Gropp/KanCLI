package de.thws.fiw.backendsystems.adapter.out.persistence;

import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.UniversitiesResult;
import de.thws.fiw.backendsystems.application.domain.results.UniversityResult;
import de.thws.fiw.backendsystems.application.port.out.PersistUniversityPort;
import de.thws.fiw.backendsystems.application.port.out.ReadAllUniversitiesPort;
import de.thws.fiw.backendsystems.application.port.out.ReadUniversityByIdPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class PersistenceJpaAdapter implements PersistUniversityPort, ReadUniversityByIdPort, ReadAllUniversitiesPort
{
	@Inject
	private EntityManager entityManager;

	@Transactional
	@Override public void persistUniversity( University university )
	{
		final var databaseModel = toEntity( university );
		this.entityManager.persist( databaseModel );
		university.setId( new UniversityId( databaseModel.getId( ) ) );
	}

	@Override public UniversityResult readUniversityById( UniversityId id )
	{
		try
		{
			return Optional.ofNullable( this.entityManager.find( UniversityJpaEntity.class, id.getId( ) ) )
						   .map( r -> new UniversityResult( toDomainModel( r ) ) )
						   .orElseGet( UniversityResult::new );
		}
		catch ( IllegalArgumentException e )
		{
			e.printStackTrace( );
			return new UniversityResult( );
		}
	}

	@Override public UniversitiesResult loadAllUniversities( )
	{
		try
		{
			final var criteriaBuilder = entityManager.getCriteriaBuilder( );
			final var criteriaQuery = criteriaBuilder.createQuery( UniversityJpaEntity.class );
			final var root = criteriaQuery.from( UniversityJpaEntity.class );
			criteriaQuery.select( root );

			final var resultList = this.entityManager.createQuery( criteriaQuery ).getResultList( );
			final var domainList = toDomainModels( resultList );

			return new UniversitiesResult( domainList );
		}
		catch ( IllegalArgumentException e )
		{
			e.printStackTrace( );
			return new UniversitiesResult( );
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

	private List<University> toDomainModels( List<UniversityJpaEntity> resultList )
	{
		return resultList.stream( ).map( this::toDomainModel ).collect( Collectors.toList( ) );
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
