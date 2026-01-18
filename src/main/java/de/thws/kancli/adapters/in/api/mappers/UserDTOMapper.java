package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateUserRequest;
import de.thws.kancli.adapters.in.api.dto.UserData;
import de.thws.kancli.application.domain.models.User;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserDTOMapper extends BaseDTOMapper<User, UserData> {

	@Override
	public UserData toDTO(User user) {
		if (user == null) {
			return null;
		}

		return new UserData(
				user.getId() != null ? user.getId().value() : null,
				user.getUsername(),
				user.getEmail(),
				toInstant(user.getCreatedAt()),
				toInstant(user.getUpdatedAt())
		);
	}

	public User toDomain(CreateUserRequest req, String passwordHash) {
		if (req == null) {
			return null;
		}

		return User.createNew(req.username(), req.email(), passwordHash);
	}
}
