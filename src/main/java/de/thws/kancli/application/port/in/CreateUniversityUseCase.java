package de.thws.kancli.application.port.in;

import de.thws.kancli.application.domain.models.University;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface CreateUniversityUseCase
{
	NoContentResult create( University university );
}
