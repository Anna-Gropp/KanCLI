package de.thws.kancli.adapters.in.api.exception;

import de.thws.kancli.adapters.in.api.dto.ProblemDetail;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

@Provider
public class ExceptionHandler implements ExceptionMapper<Exception> {

	private static final Logger LOG = Logger.getLogger(ExceptionHandler.class);

	@Context
	UriInfo uriInfo;

	@Override
	public Response toResponse(Exception exception) {
		String instance = uriInfo.getRequestUri().toString();

		if (exception instanceof NotFoundException) {
			return buildResponse(404, "Not Found", exception.getMessage(), instance);
		}

		if (exception instanceof IllegalArgumentException) {
			return buildResponse(400, "Bad Request", exception.getMessage(), instance);
		}

		LOG.error("Unexpected error", exception);
		return buildResponse(500, "Internal Server Error",
				"An unexpected error occurred", instance);
	}

	private Response buildResponse(int status, String title, String detail, String instance) {
		ProblemDetail problem = ProblemDetail.of(status, title, detail, instance);
		return Response.status(status)
				.type(MediaType.APPLICATION_JSON)
				.entity(problem)
				.build();
	}
}
