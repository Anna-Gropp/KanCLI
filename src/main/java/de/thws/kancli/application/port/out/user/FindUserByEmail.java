package de.thws.kancli.application.port.out.user;

import de.thws.kancli.application.domain.results.UserResult;

public interface FindUserByEmail {
	UserResult findByEmail(String email);
}