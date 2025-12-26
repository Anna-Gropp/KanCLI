package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.port.in.Result;

public interface CreateUser {

	Result<User> execute(CreateUserCommand command);

	record CreateUserCommand(
			String username,
			String email,
			String password
	) {
	}
}