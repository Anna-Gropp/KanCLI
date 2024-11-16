package de.thws.fiw.backendsystems.adapters.in.api.exceptions;

import io.netty.handler.codec.http.HttpResponseStatus;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class IllegalUpdateExceptionMapper implements ExceptionMapper<IllegalUpdateException> {
    @Override
    public Response toResponse(IllegalUpdateException exception) {
        return Response.status(HttpResponseStatus.BAD_REQUEST.code()).entity(exception.getMessage()).build();
    }
}
