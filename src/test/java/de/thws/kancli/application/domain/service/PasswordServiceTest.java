package de.thws.kancli.application.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PasswordServiceTest {
	@Test
	void hashAndVerify() {
		String hash = PasswordService.hash("secret123");
		assertTrue(PasswordService.is_valid(hash, "secret123"));
	}

	@Test
	void invalid() {
		String hash = PasswordService.hash("secret123");
		assertFalse(PasswordService.is_valid(hash, "wrongpassword"));
	}
}
