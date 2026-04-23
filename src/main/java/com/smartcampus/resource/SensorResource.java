package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Sensor;
import com.smartcampus.store.DataStore;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // ═══════════════════════════════════════════════════════════════
    //  GET /api/v1/sensors          — returns ALL sensors
    //  GET /api/v1/sensors?type=CO2 — returns only CO2 sensors
    //
    //  @QueryParam("type") reads the ?type= part of the URL.
    //  If no ?type= is provided, 'type' will be null.
    // ═══════════════════════════════════════════════════════════════
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensorList = new ArrayList<>(DataStore.getSensors().values());

        // Apply filter if type query param was provided
        if (type != null && !type.trim().isEmpty()) {
            sensorList = sensorList.stream()
                .filter(s -> s.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("count", sensorList.size());
        if (type != null && !type.isEmpty()) {
            response.put("appliedFilter", "type=" + type);
        }
        response.put("data", sensorList);
        return Response.ok(response).build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  GET /api/v1/sensors/{sensorId}
    //  Returns a single sensor by its ID
    // ═══════════════════════════════════════════════════════════════
    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = DataStore.getSensors().get(sensorId);

        if (sensor == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 404);
            error.put("message", "Sensor '" + sensorId + "' not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", sensor);
        return Response.ok(response).build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  POST /api/v1/sensors
    //  Registers a new sensor.
    //
    //  @Consumes(APPLICATION_JSON) means:
    //  - Accept ONLY JSON request bodies
    //  - If client sends text/plain or application/xml, JAX-RS
    //    automatically returns 415 Unsupported Media Type
    // ═══════════════════════════════════════════════════════════════
    @POST
    public Response createSensor(Sensor sensor) {

        // Validation: sensor ID required
        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 400);
            error.put("message", "Sensor 'id' field is required.");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        // DEPENDENCY VALIDATION: the roomId must refer to a real existing room
        // If it doesn't, we throw LinkedResourceNotFoundException
        // Our custom mapper will return HTTP 422
        if (sensor.getRoomId() == null || sensor.getRoomId().trim().isEmpty()) {
            throw new LinkedResourceNotFoundException(
                "Sensor registration failed: 'roomId' field is required.");
        }
        if (!DataStore.getRooms().containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "Sensor registration failed: Room with ID '" + sensor.getRoomId() +
                "' does not exist in the system. Create the room first.");
        }

        // Check for duplicate sensor IDs
        if (DataStore.getSensors().containsKey(sensor.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 409);
            error.put("message", "Sensor with ID '" + sensor.getId() + "' already exists.");
            return Response.status(Response.Status.CONFLICT).entity(error).build();
        }

        // Default status to ACTIVE if not provided
        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            sensor.setStatus("ACTIVE");
        }

        // Save sensor to DataStore
        DataStore.getSensors().put(sensor.getId(), sensor);

        // Initialize an empty readings list for this sensor
        DataStore.getReadings().put(sensor.getId(), new ArrayList<>());

        // LINK: Add this sensor's ID to the room's sensorIds list
        DataStore.getRooms().get(sensor.getRoomId()).getSensorIds().add(sensor.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Sensor '" + sensor.getId() + "' registered and linked to room '" + sensor.getRoomId() + "'.");
        response.put("data", sensor);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  SUB-RESOURCE LOCATOR: /api/v1/sensors/{sensorId}/readings
    //
    //  This is NOT a normal endpoint method — notice there is no
    //  @GET, @POST, etc. annotation on this method.
    //
    //  Instead, it's a "locator" — when JAX-RS sees a request for
    //  /sensors/TEMP-001/readings, it calls THIS method, gets back
    //  an instance of SensorReadingResource, and then routes the
    //  request (GET or POST) to THAT class.
    //
    //  WHY? Separation of concerns. Reading management logic lives
    //  in SensorReadingResource, keeping SensorResource clean.
    // ═══════════════════════════════════════════════════════════════
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        // Pass the sensorId context to the sub-resource
        return new SensorReadingResource(sensorId);
    }
}
