package de.thws.fiw.backendsystems.application.port.out;

import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.UniversityResult;

public interface ReadUniversityByIdPort
{
	UniversityResult readUniversityById( UniversityId id );
}
