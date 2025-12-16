package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.UniversitiesResult;

public interface ReadAllUniversitiesPort
{
	UniversitiesResult loadAllUniversities( );
}
