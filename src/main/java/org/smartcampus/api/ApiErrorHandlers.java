package org.smartcampus.api;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

public class ApiErrorHandlers {

    // Custom domain exceptions
    public static class RoomNotEmptyException extends RuntimeException {
        public RoomNotEmptyException(String message) { super(message); }
    }

    public static class LinkedResourceNotFoundException extends RuntimeException {
        public LinkedResourceNotFoundException(String message) { super(message); }
    }

    public static class SensorUnavailableException extends RuntimeException {
        public SensorUnavailableException(String message) { super(message); }
    }

    // JAX-RS Exception Mappers to format error responses
    @Provider
    public static class RoomNotEmptyMapper implements ExceptionMapper<RoomNotEmptyException> {
        @Override
        public Response toResponse(RoomNotEmptyException ex) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"" + ex.getMessage() + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
    }

    @Provider
    public static class LinkedResourceNotFoundMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
        @Override
        public Response toResponse(LinkedResourceNotFoundException ex) {
            return Response.status(422)
                    .entity("{\"error\":\"" + ex.getMessage() + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
    }

    @Provider
    public static class SensorUnavailableMapper implements ExceptionMapper<SensorUnavailableException> {
        @Override
        public Response toResponse(SensorUnavailableException ex) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"" + ex.getMessage() + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
    }

    // Global interceptor for unhandled runtime exceptions
    @Provider
    public static class GlobalMapper implements ExceptionMapper<Throwable> {
        @Override
        public Response toResponse(Throwable ex) {
            ex.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"An unexpected internal server error occurred.\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
    }
}