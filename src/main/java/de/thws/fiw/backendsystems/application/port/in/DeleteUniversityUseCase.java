package de.thws.fiw.backendsystems.application.port.in;

import de.thws.fiw.backendsystems.application.domain.models.UniversityId;

public interface DeleteUniversityUseCase
{
	void deleteUniversityById( UniversityId universityId );
}
