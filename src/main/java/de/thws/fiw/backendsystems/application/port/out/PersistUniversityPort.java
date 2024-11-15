package de.thws.fiw.backendsystems.application.port.out;

import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.results.NoContentResult;

public interface PersistUniversityPort
{
	NoContentResult persistUniversity( University university );
}
