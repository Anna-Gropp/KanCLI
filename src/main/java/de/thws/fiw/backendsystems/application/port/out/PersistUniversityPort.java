package de.thws.fiw.backendsystems.application.port.out;

import de.thws.fiw.backendsystems.application.domain.models.University;

public interface PersistUniversityPort
{
	void persistUniversity( University university );
}
