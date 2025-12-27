package de.thws.kancli.application.port.in;

import java.util.Optional;
import java.util.function.Function;

public sealed interface Result<T> {

	String NOT_FOUND = "NOT_FOUND";
	String ALREADY_EXISTS = "ALREADY_EXISTS";
	String VALIDATION_ERROR = "VALIDATION_ERROR";
	String CONFLICT = "CONFLICT";

	default boolean isSuccess() {
		return this instanceof Success;
	}

	default boolean isFailure() {
		return this instanceof Failure;
	}

	default Optional<T> getValue() {
		return this instanceof Success<T>(T value) ? Optional.ofNullable(value) : Optional.empty();
	}

	default Optional<String> getError() {
		return this instanceof Failure<T> f ? Optional.of(f.message()) : Optional.empty();
	}

	default Optional<String> getErrorCode() {
		return this instanceof Failure<T> f ? Optional.of(f.errorCode()) : Optional.empty();
	}

	default <U> Result<U> map(Function<T, U> mapper) {
		return switch (this) {
			case Success<T> s -> new Success<>(mapper.apply(s.value()));
			case Failure<T> f -> new Failure<>(f.errorCode(), f.message());
		};
	}

	record Success<T>(T value) implements Result<T> {
	}

	record Failure<T>(String errorCode, String message) implements Result<T> {
	}
}