package de.thws.fiw.backendsystems.adapters.out.persistence;

import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.NoContentResult;
import de.thws.fiw.backendsystems.application.domain.results.UniversitiesResult;
import de.thws.fiw.backendsystems.application.domain.results.UniversityResult;
import de.thws.fiw.backendsystems.application.port.out.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PersistenceJpaAdapter implements PersistUniversityPort, ReadUniversityByIdPort, ReadAllUniversitiesPort,
	UpdateUniversityPort, DeleteUniversityPort
{
	private Mapper mapper = new Mapper( );

	@Inject
	private EntityManager entityManager;

	@Transactional
	@Override public NoContentResult persistUniversity( University university )
	{
		final var returnValue = new NoContentResult( );

		try
		{
			final var databaseModel = this.mapper.toEntity( university );
			this.entityManager.persist( databaseModel );
			university.setId( new UniversityId( databaseModel.getId( ) ) );
		}
		catch ( Exception e )
		{
			returnValue.setError( );
		}

		return returnValue;
	}

	@Override public UniversityResult readUniversityById( UniversityId id )
	{
		var returnValue = new UniversityResult( );

		try
		{
			final var requestedModel = this.entityManager.find( UniversityJpaEntity.class, id.getId( ) );
			if ( requestedModel != null )
			{
				returnValue = new UniversityResult( this.mapper.toDomainModel( requestedModel ) );
			}
		}
		catch ( Exception e )
		{
			returnValue.setError( );
		}

		return returnValue;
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
			final var domainList = this.mapper.toDomainModels( resultList );

			return new UniversitiesResult( domainList );
		}
		catch( Exception e )
		{
			return new UniversitiesResult( );
		}
	}

	@Transactional
	@Override public NoContentResult deleteUniversity( University university )
	{
		var returnValue = new NoContentResult( );

		try
		{
			final var universityEntity = this.entityManager.find( UniversityJpaEntity.class, university.getId( ).getId( ) );
			this.entityManager.remove( universityEntity );
		} catch( Exception e )
		{
			returnValue.setError( );
		}

		return returnValue;
	}

	@Transactional
	@Override public NoContentResult updateUniversity( University university )
	{
		var returnValue = new NoContentResult( );

		try
		{
			final var databaseModel = this.mapper.toEntity( university );
			this.entityManager.merge( databaseModel );
		}
		catch( Exception e )
		{
			returnValue.setError(  );
		}

		return returnValue;
	}
}
