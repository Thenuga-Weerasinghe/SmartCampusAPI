package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

// @Path("/") means this handles requests to the root path
// Since our base URI is http://localhost:8080/api/v1/
// this handles GET http://localhost:8080/api/v1/
@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)  // We return JSON
    public Response discover() {

        // Build the response as a Map — Jackson converts this to JSON
        Map<String, Object> response = new HashMap<>();
        response.put("api", "Smart Campus Sensor and Room Management API");
        response.put("version", "1.0.0");
        response.put("status", "operational");
        response.put("description", "RESTful API for managing campus rooms and sensors");
        response.put("contact", "admin@smartcampus.westminster.ac.uk");
        response.put("builtWith", "Java JAX-RS (Jersey 2.41) + Grizzly Embedded Server");

        // Resource collection URLs — tells clients WHERE to find resources
        Map<String, String> resources = new HashMap<>();
        resources.put("rooms", "http://localhost:8080/api/v1/rooms");
        resources.put("sensors", "http://localhost:8080/api/v1/sensors");
        response.put("resources", resources);

        // HATEOAS links — hypermedia navigation
        // This is what makes a REST API "mature" (Level 3 of Richardson Maturity Model)
        Map<String, String> links = new HashMap<>();
        links.put("self",    "http://localhost:8080/api/v1/");
        links.put("rooms",   "http://localhost:8080/api/v1/rooms");
        links.put("sensors", "http://localhost:8080/api/v1/sensors");
        response.put("_links", links);

        // HTTP 200 OK — everything is fine, here is the data
        return Response.ok(response).build();
    }
}
