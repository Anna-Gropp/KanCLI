package de.thws.kancli.application.port.out.user;

import de.thws.kancli.application.domain.results.UserResult;

public interface FindUserByUsername {
	UserResult findByUsername(String username);
}