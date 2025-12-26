package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.User;

public class UserResult extends SingleModelResult<User> {

    public UserResult() {
        super();
    }

    public UserResult(final User user) {
        super(user);
    }
}