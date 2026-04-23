package com.smartcampus.exception;

/**
 * Thrown when a room deletion is attempted but the room still
 * has sensors registered to it. This prevents data orphans.
 *
 * This exception is caught by RoomNotEmptyExceptionMapper,
 * which converts it into an HTTP 409 Conflict response.
 */
public class RoomNotEmptyException extends RuntimeException {

    public RoomNotEmptyException(String message) {
        super(message);
    }
}
