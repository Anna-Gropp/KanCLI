package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.results.UserResult;

public interface CreateUser {
	UserResult create(User user);
}