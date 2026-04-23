package com.smartcampus.filter;

import java.io.IOException;
import java.util.logging.Logger;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;

// @Provider — auto-registered by Jersey's package scanning
// Implements BOTH request and response filter interfaces
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    // ─── Runs BEFORE the request reaches a resource method ───────
    // ContainerRequestContext gives us information about the incoming request
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String method = requestContext.getMethod();  // e.g. "GET", "POST"
        String uri = requestContext.getUriInfo().getRequestUri().toString();

        LOGGER.info("┌── INCOMING REQUEST ─────────────────────────────────────");
        LOGGER.info("│  Method : " + method);
        LOGGER.info("│  URI    : " + uri);
        LOGGER.info("└─────────────────────────────────────────────────────────");
    }

    // ─── Runs AFTER the response is ready to be sent ─────────────
    // ContainerResponseContext gives us information about the outgoing response
    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        int statusCode = responseContext.getStatus();
        String method = requestContext.getMethod();
        String uri = requestContext.getUriInfo().getRequestUri().toString();

        // Determine if this was a success or error response
        String statusLabel = (statusCode >= 200 && statusCode < 300) ? "✓ SUCCESS" : "✗ ERROR";

        LOGGER.info("┌── OUTGOING RESPONSE ────────────────────────────────────");
        LOGGER.info("│  Status  : " + statusCode + " " + statusLabel);
        LOGGER.info("│  Method  : " + method);
        LOGGER.info("│  URI     : " + uri);
        LOGGER.info("└─────────────────────────────────────────────────────────");
    }
}
