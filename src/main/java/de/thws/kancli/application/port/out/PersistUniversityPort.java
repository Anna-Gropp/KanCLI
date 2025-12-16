package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.University;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface PersistUniversityPort
{
	NoContentResult persistUniversity( University university );
}
