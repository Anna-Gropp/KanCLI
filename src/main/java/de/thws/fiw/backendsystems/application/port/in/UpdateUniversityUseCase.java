package de.thws.fiw.backendsystems.application.port.in;

import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.NoContentResult;

public interface UpdateUniversityUseCase
{
	NoContentResult updateUniversity( UniversityId universityId, University university );
}
