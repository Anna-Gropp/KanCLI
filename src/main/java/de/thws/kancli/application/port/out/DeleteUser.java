package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface DeleteUser {
	NoContentResult deleteById(UserId id);
}