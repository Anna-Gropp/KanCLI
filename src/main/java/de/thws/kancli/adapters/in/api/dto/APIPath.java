package de.thws.kancli.adapters.in.api.dto;

public enum APIPath {
	// Would probably be cool to have strong type-safety here
	// page,size is always a num
	// and sort is probably always a type of enum?
	// having these only logically connected but not in code
	// makes this not that cool BUT we'd have to override
	// Jakartas UriBuilder to accept this enum for queryParam() :/
	// thought are always welcome
	BASE(Path.BASE),
	USER(Path.USER),
	PROJECT(Path.PROJECT),
	TASK(Path.TASK),
	TAG(Path.TAG);

	private final String path;

	APIPath(String path) {
		this.path = path;
	}

	public String path() {
		return path;
	}

	@Override
	public String toString() {
		return this.path();
	}

	// Nested class holds the compile-time constants
	// Needed for jax-rs @QueryParam
	// @QueryParam(QueryParam.Param.PAGE) (a bit wordy but hey ¯\_ (ᵕ—ᴗ—)_/¯)
	public static final class Path {
		public static final String BASE = "/api";
		// silent rebellion against plurals in api language
		// we have to use the plural for the course but I think
		// singular is better c:
		public static final String USER = "/users";
		public static final String PROJECT = "/projects";
		public static final String TASK = "/tasks";
		public static final String TAG = "/tags";

		private Path() {
		}
	}
}