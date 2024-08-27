package de.thws.fiw.backendsystems.application.port.in;

import de.thws.fiw.backendsystems.domain.UniversityId;
import de.thws.fiw.backendsystems.domain.UniversityResult;

public interface LoadUniversityByIdUseCase
{
	UniversityResult loadUniversityById( UniversityId id );
}
