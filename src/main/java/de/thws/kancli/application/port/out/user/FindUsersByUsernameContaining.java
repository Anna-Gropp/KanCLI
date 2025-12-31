package de.thws.kancli.application.port.out.user;

import de.thws.kancli.application.domain.results.UsersResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindUsersByUsernameContaining {
	UsersResult findByUsernameContaining(String username, PageRequest pageRequest);
}