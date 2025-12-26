package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.UserResult;

public interface FindUserById {
	UserResult findById(UserId id);
}