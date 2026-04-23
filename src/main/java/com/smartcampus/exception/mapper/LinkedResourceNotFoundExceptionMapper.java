package com.smartcampus.exception.mapper;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;

@Provider
public class LinkedResourceNotFoundExceptionMapper
        implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", "error");
        error.put("httpCode", 422);
        error.put("errorType", "LINKED_RESOURCE_NOT_FOUND");
        error.put("message", exception.getMessage());
        error.put("hint", "Verify the roomId exists by calling GET /api/v1/rooms/{roomId} first.");

        // HTTP 422 Unprocessable Entity
        // The JSON was valid (we understood it), but the CONTENT is wrong
        // (the roomId references a room that doesn't exist)
        return Response
            .status(422)
            .type(MediaType.APPLICATION_JSON)
            .entity(error)
            .build();
    }
}
