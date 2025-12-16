package de.thws.kancli.application.port.in;

import de.thws.kancli.application.domain.models.UniversityId;
import de.thws.kancli.application.domain.results.UniversityResult;

public interface LoadUniversityByIdUseCase
{
	UniversityResult loadUniversityById( UniversityId id );
}
