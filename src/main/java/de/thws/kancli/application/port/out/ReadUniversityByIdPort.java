package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.UniversityId;
import de.thws.kancli.application.domain.results.UniversityResult;

public interface ReadUniversityByIdPort
{
	UniversityResult readUniversityById( UniversityId id );
}
