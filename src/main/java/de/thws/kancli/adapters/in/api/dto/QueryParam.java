package de.thws.kancli.adapters.in.api.dto;

public enum QueryParam {
	// Would probably be cool to have strong type-safety here
	// page,size is always a num
	// and sort is probably always a type of enum?
	// having these only logically connected but not in code
	// makes this not that cool BUT we'd have to override
	// Jakartas UriBuilder to accept this enum for queryParam() :/
	// thought are always welcome
	PAGE(Param.PAGE),
	SIZE(Param.SIZE),
	SORT(Param.SORT),
	FILTER(Param.FILTER);

	private final String value;

	QueryParam(String value) {
		this.value = value;
	}

	public String val() {
		return value;
	}

	@Override
	public String toString() {
		return this.val();
	}

	// Nested class holds the compile-time constants
	// Needed for jax-rs @QueryParam
	// @QueryParam(QueryParam.Param.PAGE) (a bit wordy but hey ¯\_ (ᵕ—ᴗ—)_/¯)
	public static final class Param {
		public static final String PAGE = "page";
		public static final String SIZE = "size";
		public static final String SORT = "sort";
		public static final String FILTER = "filter";

		private Param() {
		}
	}
}