package de.thws.kancli.adapters.in.api.exception;

import de.thws.kancli.adapters.in.api.dto.ProblemDetail;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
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
			return buildResponse(Status.NOT_FOUND, exception.getMessage(), instance);
		}

		if (exception instanceof IllegalArgumentException) {
			return buildResponse(Status.BAD_REQUEST, exception.getMessage(), instance);
		}

		LOG.error("Unexpected error", exception);
		return buildResponse(Status.INTERNAL_SERVER_ERROR, "An unexpected error occurred", instance);
	}

	private Response buildResponse(Status status, String detail, String instance) {
		ProblemDetail problem = ProblemDetail.of(status, detail, instance);
		return Response.status(status)
				.type(MediaType.APPLICATION_JSON)
				.entity(problem)
				.build();
	}
}
