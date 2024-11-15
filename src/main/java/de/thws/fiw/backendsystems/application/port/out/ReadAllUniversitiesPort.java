package de.thws.fiw.backendsystems.application.port.out;

import de.thws.fiw.backendsystems.application.domain.results.UniversitiesResult;

public interface ReadAllUniversitiesPort
{
	UniversitiesResult loadAllUniversities( );
}
