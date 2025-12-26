package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

public interface UpdateUser {

	Result<User> execute(UpdateUserCommand command);

	record UpdateUserCommand(
			UserId userId,
			String username,
			String email,
			String password
	) {
	}
}