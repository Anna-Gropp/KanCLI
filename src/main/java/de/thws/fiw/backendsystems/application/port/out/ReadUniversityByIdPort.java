package de.thws.fiw.backendsystems.application.port.out;

import de.thws.fiw.backendsystems.domain.UniversityId;
import de.thws.fiw.backendsystems.domain.UniversityResult;

public interface ReadUniversityByIdPort
{
	UniversityResult readUniversityById( UniversityId id );
}
