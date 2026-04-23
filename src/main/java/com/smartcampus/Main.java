package com.smartcampus;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import java.io.IOException;
import java.net.URI;

public class Main {

    // The base URL where our API lives
    // Everything after this is defined by @Path annotations
    public static final String BASE_URI = "http://localhost:8080/api/v1/";

    public static void main(String[] args) throws IOException {

        // ResourceConfig is Jersey's version of "application settings"
        // .packages("com.smartcampus") tells Jersey: scan all classes in this package
        // and register anything annotated with @Path, @Provider, etc.
        // JacksonFeature enables automatic JSON ↔ Java conversion
        final ResourceConfig rc = new ResourceConfig()
                .packages("com.smartcampus")
                .register(JacksonFeature.class);

        // Create and start the Grizzly HTTP server
        // This binds to port 8080 on your local machine
        final HttpServer server = GrizzlyHttpServerFactory
                .createHttpServer(URI.create(BASE_URI), rc);

        // Print a startup banner so we know it worked
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║     SMART CAMPUS API — RUNNING                   ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.println("║  Base URL : " + BASE_URI + "              ║");
        System.out.println("║  Rooms    : " + BASE_URI + "rooms         ║");
        System.out.println("║  Sensors  : " + BASE_URI + "sensors       ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.println("║  Press ENTER to stop the server...               ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // Wait for the user to press ENTER, then shut down gracefully
        System.in.read();
        server.shutdownNow();
        System.out.println("Server stopped. Goodbye!");
    }
}
