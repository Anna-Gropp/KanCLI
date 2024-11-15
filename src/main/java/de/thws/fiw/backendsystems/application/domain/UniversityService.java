package de.thws.fiw.backendsystems.application.domain;

import com.github.javafaker.Faker;
import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.UniversitiesResult;
import de.thws.fiw.backendsystems.application.domain.results.UniversityResult;
import de.thws.fiw.backendsystems.application.port.in.CreateUniversityUseCase;
import de.thws.fiw.backendsystems.application.port.in.LoadAllUniversitiesUseCase;
import de.thws.fiw.backendsystems.application.port.in.LoadUniversityByIdUseCase;
import de.thws.fiw.backendsystems.application.port.out.PersistUniversityPort;
import de.thws.fiw.backendsystems.application.port.out.ReadAllUniversitiesPort;
import de.thws.fiw.backendsystems.application.port.out.ReadUniversityByIdPort;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.stream.IntStream;

@ApplicationScoped
public class UniversityService implements CreateUniversityUseCase, LoadUniversityByIdUseCase, LoadAllUniversitiesUseCase
{
	private final Faker faker = new Faker( );

	@Inject
	private PersistUniversityPort persistUniversityPort;

	@Inject
	private ReadUniversityByIdPort readUniversityByIdPort;

	@Inject
	private ReadAllUniversitiesPort readAllUniversitiesPort;

	public UniversityService( )
	{
	}

	@Override public void create( University university )
	{
		this.persistUniversityPort.persistUniversity( university );
	}

	@Override public UniversityResult loadUniversityById( UniversityId id )
	{
		return this.readUniversityByIdPort.readUniversityById( id );
	}

	@Override public UniversitiesResult loadAllUniversities( )
	{
		return this.readAllUniversitiesPort.loadAllUniversities();
	}

	@PostConstruct
	public void populate( )
	{
		IntStream.range( 0, 100 ).forEach( _ -> createModel( ) );
	}

	private void createModel( )
	{
		final var model = new University( );
		final var city = this.faker.address( ).city( );

		model.setUniversityName( "Fachhochschule " + city );
		model.setUniversityCity( city );
		model.setUniversityCountry( this.faker.address( ).country( ) );

		create( model );
	}
}
