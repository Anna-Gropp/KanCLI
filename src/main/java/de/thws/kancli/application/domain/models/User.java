package de.thws.kancli.application.domain.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class User {
    private final UserId id;
    private String username;
    private String email;
    private String passwordHash;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Private constructor to enforce use of factory methods
    private User(
        UserId id, 
        String username,
        String email,
        String passwordHash,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        this.id = id;
        this.username = validateUsername(username);
        this.email = validateEmail(email);
        this.passwordHash = validatePasswordHash(passwordHash);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static User createNew(String username, String email, String passwordHash) {
        LocalDateTime now = LocalDateTime.now();
        return new User(null, username, email, passwordHash, now, now);
    }

    public static User reconstitute(
        UserId id,
        String username,
        String email,
        String passwordHash,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        return new User(id, username, email, passwordHash, createdAt, updatedAt);
    }

    private static String validateUsername(String username) {
        if (username == null || username.isBlank() || username.length() < 3 || username.length() > 50) {
            throw new IllegalArgumentException("Username must be 3-50 characters");
        }
        return username;
    }

    private static String validateEmail(String email) {
        if (email == null || !email.matches("^[^@]+@[^@]+\\.[^@]+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return email;
    }

    private static String validatePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be null or blank");
        }
        return passwordHash;
    }

    public void updateUsername(String newUsername) {
        this.username = validateUsername(newUsername);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateEmail(String newEmail) {
        this.email = validateEmail(newEmail);
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePassword(String newPasswordHash) {
        this.passwordHash = validatePasswordHash(newPasswordHash);
        this.updatedAt = LocalDateTime.now();
    }

    public UserId getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public boolean hasId() {
        return id != null;
    }
}
