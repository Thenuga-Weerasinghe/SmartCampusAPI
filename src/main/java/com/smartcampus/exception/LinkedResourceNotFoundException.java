package com.smartcampus.exception;

/**
 * Thrown when a request references a resource (e.g., a roomId)
 * that does not exist in the system.
 *
 * Example: POST /sensors with roomId="GHOST-999"
 * where GHOST-999 is not a known room.
 *
 * Mapped to HTTP 422 Unprocessable Entity by
 * LinkedResourceNotFoundExceptionMapper.
 */
public class LinkedResourceNotFoundException extends RuntimeException {

    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
