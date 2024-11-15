package de.thws.fiw.backendsystems.application.port.in;

import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.UniversityResult;

public interface LoadUniversityByIdUseCase
{
	UniversityResult loadUniversityById( UniversityId id );
}
