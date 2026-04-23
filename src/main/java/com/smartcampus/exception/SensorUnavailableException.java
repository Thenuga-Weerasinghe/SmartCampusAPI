package com.smartcampus.exception;

/**
 * Thrown when a reading POST is attempted on a sensor that
 * is not in ACTIVE status (e.g., MAINTENANCE or OFFLINE).
 *
 * Mapped to HTTP 403 Forbidden by SensorUnavailableExceptionMapper.
 *
 * Why 403 (Forbidden) instead of 400 (Bad Request)?
 * The request is syntactically correct. The problem is that the
 * CLIENT IS NOT PERMITTED to perform this action on this sensor
 * in its current state. That's exactly what 403 means.
 */
public class SensorUnavailableException extends RuntimeException {

    public SensorUnavailableException(String message) {
        super(message);
    }
}
