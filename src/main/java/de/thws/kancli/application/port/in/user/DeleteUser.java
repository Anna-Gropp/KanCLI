package de.thws.kancli.application.port.in.user;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteUser {
	Result<Void> execute(UserId id);
}