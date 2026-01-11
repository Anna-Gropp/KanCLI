package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.UserRepositoryImpl;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.UserResult;
import de.thws.kancli.application.domain.results.UsersResult;
import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.user.CreateUser;
import de.thws.kancli.application.port.in.user.DeleteUser;
import de.thws.kancli.application.port.in.user.GetAllUsers;
import de.thws.kancli.application.port.in.user.GetUser;
import de.thws.kancli.application.port.in.user.UpdateUser;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

//  injection helper -> Injects dependencies via reflection
    private static void inject(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject field '" + fieldName + "' into " + target.getClass(), e);
        }
    }

    private static User reconstituted(long id, String username, String email, String hash) {
        LocalDateTime now = LocalDateTime.now();
        return User.reconstitute(UserId.of(id), username, email, hash, now.minusDays(1), now);
    }

    private static void assertFailure(Result<?> r, Result.ERROR code) {
        assertTrue(r.isFailure(), "Expected failure");
        assertEquals(code.name(), r.getErrorCode().orElse(null), "Wrong error code");
        assertTrue(r.getError().isPresent(), "Expected error message");
    }

    private static <T> T assertSuccess(Result<T> r) {
        assertTrue(r.isSuccess(), "Expected success");
        return r.getValue().orElseThrow();
    }


// Fakes
//In-Memory Fake for UserRepositoryImpl. -> Simulates repository behavior

    static class FakeUserRepository extends UserRepositoryImpl {

        private final Map<Long, User> usersById = new HashMap<>();
        private long nextId = 1;

        private Integer forcedTotal = null;

        public void setForcedTotal(Integer total) {
            this.forcedTotal = total;
        }

        public User seedUser(long id, String username, String email) {
            User u = reconstituted(id, username, email, "HASH(seed)");
            usersById.put(id, u);
            nextId = Math.max(nextId, id + 1);
            return u;
        }

        @Override
        public UserResult findById(UserId userId) {
            User u = usersById.get(userId.value());
            return (u == null) ? new UserResult() : new UserResult(u);
        }

        @Override
        public UserResult findByUsername(String username) {
            return usersById.values().stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst()
                    .map(UserResult::new)
                    .orElseGet(UserResult::new);
        }

        @Override
        public UserResult findByEmail(String email) {
            return usersById.values().stream()
                    .filter(u -> u.getEmail().equals(email))
                    .findFirst()
                    .map(UserResult::new)
                    .orElseGet(UserResult::new);
        }

        @Override
        public UserResult create(User user) {
            User stored = User.reconstitute(
                    UserId.of(nextId++),
                    user.getUsername(),
                    user.getEmail(),
                    user.getPasswordHash(),
                    user.getCreatedAt(),
                    user.getUpdatedAt()
            );
            usersById.put(stored.getId().value(), stored);
            return new UserResult(stored);
        }

        @Override
        public UserResult update(User user) {
            usersById.put(user.getId().value(), user);
            return new UserResult(user);
        }

        @Override
        public NoContentResult deleteById(UserId id) {
            usersById.remove(id.value());
            return new NoContentResult();
        }

        @Override
        public UsersResult findAll(PageRequest pageRequest) {
            List<User> sorted = usersById.values().stream()
                    .sorted(Comparator.comparingLong(u -> u.getId().value()))
                    .collect(Collectors.toList());

            List<User> pageContent = slice(sorted, pageRequest);

            UsersResult r = new UsersResult(pageContent, 0);
            int total = (forcedTotal != null) ? forcedTotal : sorted.size();
            r.setTotalNumberOfResult(total);
            return r;
        }

        @Override
        public UsersResult findByUsernameContaining(String filter, PageRequest pageRequest) {
            List<User> filtered = usersById.values().stream()
                    .filter(u -> u.getUsername().contains(filter))
                    .sorted(Comparator.comparingLong(u -> u.getId().value()))
                    .collect(Collectors.toList());

            List<User> pageContent = slice(filtered, pageRequest);

            UsersResult r = new UsersResult(pageContent, 0);
            int total = (forcedTotal != null) ? forcedTotal : filtered.size();
            r.setTotalNumberOfResult(total);
            return r;
        }

        private List<User> slice(List<User> items, PageRequest pr) {
            int from = Math.min(pr.offset(), items.size());
            int to = Math.min(from + pr.size(), items.size());
            return items.subList(from, to);
        }
    }


// Create user tests -> Tests user creation
    @Nested
    class CreateUserTests {


        @Test
        void createUser_success() {
            var repo = new FakeUserRepository();

            var handler = new UserService.CreateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new CreateUser.CreateUserCommand("alice", "alice@example.com", "pw");

            Result<User> res = handler.execute(cmd);

            assertTrue(res.isSuccess());
            User user = res.getValue().orElseThrow();

            assertEquals("alice", user.getUsername());
            assertEquals("alice@example.com", user.getEmail());

            String hash = user.getPasswordHash();
            assertNotNull(hash);
            assertFalse(hash.isBlank());
            assertTrue(hash.startsWith("$argon2id$"));
            assertTrue(PasswordService.is_valid(hash, "pw"));
        }


        @Test
        void createUser_duplicateUsername() {
            var repo = new FakeUserRepository();
            repo.seedUser(1L, "alice", "x@x.de");

            var handler = new UserService.CreateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new CreateUser.CreateUserCommand("alice", "alice@example.com", "pw");
            Result<User> res = handler.execute(cmd);

            assertFailure(res, Result.ERROR.ALREADY_EXISTS);
        }

        @Test
        void createUser_duplicateEmail() {
            var repo = new FakeUserRepository();
            repo.seedUser(1L, "bob", "alice@example.com");

            var handler = new UserService.CreateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new CreateUser.CreateUserCommand("alice", "alice@example.com", "pw");
            Result<User> res = handler.execute(cmd);

            assertFailure(res, Result.ERROR.ALREADY_EXISTS);
        }

        @Test
        void createUser_invalidData() {
            var repo = new FakeUserRepository();

            var handler = new UserService.CreateUserHandler();
            inject(handler, "userRepo", repo);

            // username < 3 => User.createNew wirft IllegalArgumentException => VALIDATION_ERROR
            var cmd = new CreateUser.CreateUserCommand("ab", "ab@example.com", "pw");
            Result<User> res = handler.execute(cmd);

            assertFailure(res, Result.ERROR.VALIDATION_ERROR);
        }
    }


// Get user tests -> Tests user found / not found
    @Nested
    class GetUserTests {

        @Test
        void getUser_found() {
            var repo = new FakeUserRepository();
            User seeded = repo.seedUser(1L, "alice", "alice@example.com");

            var handler = new UserService.GetUserHandler();
            inject(handler, "userRepo", repo);

            Result<User> res = handler.execute(seeded.getId());

            User u = assertSuccess(res);
            assertEquals("alice", u.getUsername());
        }

        @Test
        void getUser_notFound() {
            var repo = new FakeUserRepository();

            var handler = new UserService.GetUserHandler();
            inject(handler, "userRepo", repo);

            Result<User> res = handler.execute(UserId.of(999L));

            assertFailure(res, Result.ERROR.NOT_FOUND);
        }
    }


// Get all users tests -> Tests filtering and pagination
    @Nested
    class GetAllUsersTests {

        @Test
        void getAllUsers_withoutFilter() {
            var repo = new FakeUserRepository();
            repo.seedUser(1, "alice", "a@a.de");
            repo.seedUser(2, "bob", "b@b.de");

            var handler = new UserService.GetAllUsersHandler();
            inject(handler, "userRepo", repo);

            PageRequest pr = PageRequest.of(0, 20);
            Page<User> page = handler.execute(new GetAllUsers.GetAllUsersQuery(null, pr));

            assertEquals(2, page.content().size());
            assertEquals(0, page.pageNumber());
            assertEquals(20, page.pageSize());
            assertEquals(2, page.totalElements());
            assertEquals(1, page.totalPages());
        }

        @Test
        void getAllUsers_withFilter() {
            var repo = new FakeUserRepository();
            repo.seedUser(1, "alice", "a@a.de");
            repo.seedUser(2, "bob", "b@b.de");
            repo.seedUser(3, "alicja", "c@c.de");

            var handler = new UserService.GetAllUsersHandler();
            inject(handler, "userRepo", repo);

            PageRequest pr = PageRequest.of(0, 20);
            Page<User> page = handler.execute(new GetAllUsers.GetAllUsersQuery("ali", pr));

            assertEquals(2, page.content().size());
            assertEquals(2, page.totalElements());
        }

        @Test
        void getAllUsers_pagination_totalPagesCalculated() {
            var repo = new FakeUserRepository();
            repo.seedUser(1, "alice", "a@a.de");

            repo.setForcedTotal(21);

            var handler = new UserService.GetAllUsersHandler();
            inject(handler, "userRepo", repo);

            PageRequest pr = PageRequest.of(0, 20);
            Page<User> page = handler.execute(new GetAllUsers.GetAllUsersQuery(null, pr));

            assertEquals(21, page.totalElements());
            assertEquals(2, page.totalPages()); // ceil(21/20)=2
            assertTrue(page.hasNext());
            assertTrue(page.isFirst());
            assertFalse(page.isLast());
        }
    }

// Update user tests -> Tests successful update + error cases
    @Nested
    class UpdateUserTests {

        @Test
        void updateUser_success() {
            var repo = new FakeUserRepository();

            User existing = repo.seedUser(1, "alice", "alice@a.de");
            String oldHash = existing.getPasswordHash();

            var handler = new UserService.UpdateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new UpdateUser.UpdateUserCommand(
                    existing.getId(),
                    "alice2",
                    "alice2@a.de",
                    "newpw"
            );

            Result<User> res = handler.execute(cmd);

            assertTrue(res.isSuccess());
            User updated = res.getValue().orElseThrow();

            assertEquals("alice2", updated.getUsername());
            assertEquals("alice2@a.de", updated.getEmail());

            String newHash = updated.getPasswordHash();
            assertNotNull(newHash);
            assertFalse(newHash.isBlank());
            assertTrue(newHash.startsWith("$argon2id$"));
            assertTrue(PasswordService.is_valid(newHash, "newpw"));

            assertNotEquals(oldHash, newHash);
        }


        @Test
        void updateUser_notFound() {
            var repo = new FakeUserRepository();

            var handler = new UserService.UpdateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new UpdateUser.UpdateUserCommand(UserId.of(999L), "x", null, null);
            Result<User> res = handler.execute(cmd);

            assertFailure(res, Result.ERROR.NOT_FOUND);
        }

        @Test
        void updateUser_duplicateUsername() {
            var repo = new FakeUserRepository();
            User existing = repo.seedUser(1, "alice", "alice@a.de");
            repo.seedUser(2, "taken", "t@t.de"); // anderer User

            var handler = new UserService.UpdateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new UpdateUser.UpdateUserCommand(existing.getId(), "taken", null, null);
            Result<User> res = handler.execute(cmd);

            assertFailure(res, Result.ERROR.ALREADY_EXISTS);
        }

        @Test
        void updateUser_duplicateEmail() {
            var repo = new FakeUserRepository();
            User existing = repo.seedUser(1, "alice", "alice@a.de");
            repo.seedUser(2, "bob", "taken@t.de"); // anderer User

            var handler = new UserService.UpdateUserHandler();
            inject(handler, "userRepo", repo);

            var cmd = new UpdateUser.UpdateUserCommand(existing.getId(), null, "taken@t.de", null);
            Result<User> res = handler.execute(cmd);

            assertFailure(res, Result.ERROR.ALREADY_EXISTS);
        }
    }


// Delete user tests -> Tests delete success / not found
    @Nested
    class DeleteUserTests {

        @Test
        void deleteUser_success() {
            var repo = new FakeUserRepository();
            User existing = repo.seedUser(1, "alice", "alice@a.de");

            var handler = new UserService.DeleteUserHandler();
            inject(handler, "userRepo", repo);

            Result<Void> res = handler.execute(existing.getId());

            assertTrue(res.isSuccess());
            assertTrue(repo.findById(existing.getId()).isEmpty());
        }

        @Test
        void deleteUser_notFound() {
            var repo = new FakeUserRepository();

            var handler = new UserService.DeleteUserHandler();
            inject(handler, "userRepo", repo);

            Result<Void> res = handler.execute(UserId.of(999L));

            assertFailure(res, Result.ERROR.NOT_FOUND);
        }
    }
}
