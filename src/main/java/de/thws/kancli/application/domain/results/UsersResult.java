package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.User;

import java.util.List;

public class UsersResult extends CollectionModelResult<User> {

    public UsersResult() {
        super();
    }

    public UsersResult(final List<User> users, int totalNumberOfResult) {
        super(users);
    }
}