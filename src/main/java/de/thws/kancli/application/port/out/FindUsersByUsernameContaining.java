package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.UsersResult;

public interface FindUsersByUsernameContaining {
	UsersResult findByUsernameContaining(String username, PageRequest pageRequest);
}