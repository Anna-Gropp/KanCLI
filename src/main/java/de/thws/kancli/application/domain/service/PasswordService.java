package de.thws.kancli.application.domain.service;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PasswordService {
	private static final Argon2 argon2 = Argon2Factory.create(
			Argon2Factory.Argon2Types.ARGON2id
	);

	public static String hash(String password) {
		return argon2.hash(10, 65536, 1, password.toCharArray());
	}

	public static boolean is_valid(String hash, String password) {
		return argon2.verify(hash, password.toCharArray());
	}
}
