package de.thws.kancli.adapters.in.api.dto;

public enum Method {
	GET,
	HEAD,
	POST,
	PUT,
	DELETE,
	CONNECT,
	OPTIONS,
	TRACE,
	PATCH;

	@Override
	public String toString() {
		return switch (this) {
			case GET -> "GET";
			case HEAD -> "HEAD";
			case POST -> "POST";
			case PUT -> "PUT";
			case DELETE -> "DELETE";
			case CONNECT -> "CONNECT";
			case OPTIONS -> "OPTIONS";
			case TRACE -> "TRACE";
			case PATCH -> "PATCH";
		};
	}
}
