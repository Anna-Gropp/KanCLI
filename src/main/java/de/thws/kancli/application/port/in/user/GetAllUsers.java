package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllUsers {

	Page<User> execute(GetAllUsersQuery query);

	record GetAllUsersQuery(
			String usernameFilter,
			PageRequest pageRequest
	) {
	}
}