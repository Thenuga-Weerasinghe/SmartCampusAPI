package com.smartcampus.exception.mapper;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

// ExceptionMapper<Throwable> catches EVERYTHING that isn't caught by
// a more specific mapper. This is the "last line of defense."
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable exception) {
        // Log the FULL stack trace SERVER-SIDE — only we can see this in the console
        // This is essential for debugging, but safe because it never leaves the server
        LOGGER.log(Level.SEVERE,
            "[GLOBAL ERROR MAPPER] Unexpected error caught: " + exception.getMessage(),
            exception);

        // Return a SAFE, GENERIC message to the client
        // The client learns: something went wrong, contact admin.
        // The client does NOT learn: what class failed, what line, what library version.
        Map<String, Object> error = new HashMap<>();
        error.put("status", "error");
        error.put("httpCode", 500);
        error.put("errorType", "INTERNAL_SERVER_ERROR");
        error.put("message", "An unexpected internal error occurred. Please contact the system administrator.");
        error.put("support", "admin@smartcampus.westminster.ac.uk");

        return Response
            .status(Response.Status.INTERNAL_SERVER_ERROR)
            .type(MediaType.APPLICATION_JSON)
            .entity(error)
            .build();
    }
}
