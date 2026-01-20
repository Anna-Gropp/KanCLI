package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.UserRepositoryImpl;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.UserResult;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.user.CreateUser;
import de.thws.kancli.application.port.in.user.DeleteUser;
import de.thws.kancli.application.port.in.user.GetAllUsers;
import de.thws.kancli.application.port.in.user.GetUser;
import de.thws.kancli.application.port.in.user.UpdateUser;
import de.thws.kancli.application.port.out.Page;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;


//Contains helper method hasUser(...)
@ApplicationScoped
public class UserService {

    static boolean hasUser(UserResult r) {
        return r != null && !r.isEmpty();
    }

    // extracted helpers (keep execute() shorter)
    static Result.Failure<User> usernameAlreadyExists(String username) {
        return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                "Username already exists: " + username);
    }

    static Result.Failure<User> emailAlreadyExists(String email) {
        return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                "Email already exists: " + email);
    }

    static Result.Failure<User> userNotFound(UserId id) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "User not found: " + id.value());
    }

    //Checks username and email uniqueness
    @ApplicationScoped
    public static class CreateUserHandler implements CreateUser {

        @Inject
        UserRepositoryImpl userRepo;

        @Inject
        PasswordService passwordService;

        @Override
        @Transactional
        public Result<User> execute(CreateUserCommand command) {

            // Username uniqueness (existsByUsername replacement)
            if (UserService.hasUser(userRepo.findByUsername(command.username()))) {
                return UserService.usernameAlreadyExists(command.username());
            }

            // Email uniqueness (existsByEmail replacement)
            if (UserService.hasUser(userRepo.findByEmail(command.email()))) {
                return UserService.emailAlreadyExists(command.email());
            }

            try {
                String passwordHash = PasswordService.hash(command.password());
                User user = User.createNew(command.username(), command.email(), passwordHash);

                UserResult created = userRepo.create(user);
                if (!UserService.hasUser(created)) {
                    return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "User could not be created");
                }
                return new Result.Success<>(created.getResult());

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            }
        }
    }


    //Fetches user by ID
    @ApplicationScoped
    public static class GetUserHandler implements GetUser {

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        public Result<User> execute(UserId id) {
            UserResult res = userRepo.findById(id);
            if (!UserService.hasUser(res)) {
                return UserService.userNotFound(id);
            }
            return new Result.Success<>(res.getResult());
        }
    }


    //Fetches all users with or without filter
    @ApplicationScoped
    public static class GetAllUsersHandler implements GetAllUsers {

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        public Page<User> execute(GetAllUsersQuery query) {
            var pr = query.pageRequest();
            var r = userRepo.findAll(pr);

            if (query.usernameFilter() != null && !query.usernameFilter().isBlank()) {
                r = userRepo.findByUsernameContaining(query.usernameFilter(), pr);
            }

            long total = r.getTotalNumberOfResult();
            int totalPages = (int) Math.ceil((double) total / (double) pr.size());

            return new Page<>(r.getResult(), pr.page(), pr.size(), total, totalPages);
        }}



        //Checks if the user exists and updates user data and password -> Returns success or error
    @ApplicationScoped
    public static class UpdateUserHandler implements UpdateUser {

        @Inject
        UserRepositoryImpl userRepo;

        @Inject
        PasswordService passwordService;

        @Override
        @Transactional
        public Result<User> execute(UpdateUserCommand command) {

            UserResult existingRes = userRepo.findById(command.userId());
            if (!UserService.hasUser(existingRes)) {
                return UserService.userNotFound(command.userId());
            }

            User user = existingRes.getResult();

            try {
                if (command.username() != null) {
                    if (!user.getUsername().equals(command.username())
                            && UserService.hasUser(userRepo.findByUsername(command.username()))) {
                        return UserService.usernameAlreadyExists(command.username());
                    }
                    user.updateUsername(command.username());
                }

                if (command.email() != null) {
                    if (!user.getEmail().equals(command.email())
                            && UserService.hasUser(userRepo.findByEmail(command.email()))) {
                        return UserService.emailAlreadyExists(command.email());
                    }
                    user.updateEmail(command.email());
                }

                if (command.password() != null) {
                    user.updatePassword(PasswordService.hash(command.password()));
                }

                UserResult updated = userRepo.update(user);
                if (!UserService.hasUser(updated)) {
                    return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "User could not be updated");
                }

                return new Result.Success<>(updated.getResult());

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            }
        }
    }


    //Checks if the user exists -> Deletes the user
    @ApplicationScoped
    public static class DeleteUserHandler implements DeleteUser {

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        @Transactional
        public Result<Void> execute(UserId id) {

            UserResult existingRes = userRepo.findById(id);
            if (!UserService.hasUser(existingRes)) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "User not found: " + id.value());
            }

            userRepo.deleteById(id);
            return new Result.Success<>(null);
        }
    }
}
