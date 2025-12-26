package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.UsersResult;

public interface FindAllUsers {
	UsersResult findAll(PageRequest pageRequest);
}