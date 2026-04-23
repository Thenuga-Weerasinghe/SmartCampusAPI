package com.smartcampus.resource;

import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.store.DataStore;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// No @Path here — path is set by SensorResource's sub-resource locator
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    // The ID of the sensor we're operating on
    // Passed in by SensorResource's sub-resource locator method
    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // ═══════════════════════════════════════════════════════════════
    //  GET /api/v1/sensors/{sensorId}/readings
    //  Returns full historical log of readings for this sensor
    // ═══════════════════════════════════════════════════════════════
    @GET
    public Response getReadings() {
        // Verify the sensor exists
        Sensor sensor = DataStore.getSensors().get(sensorId);
        if (sensor == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 404);
            error.put("message", "Sensor '" + sensorId + "' not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        List<SensorReading> history = DataStore.getReadings()
            .getOrDefault(sensorId, Collections.emptyList());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("sensorId", sensorId);
        response.put("sensorType", sensor.getType());
        response.put("currentValue", sensor.getCurrentValue());
        response.put("totalReadings", history.size());
        response.put("data", history);
        return Response.ok(response).build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  POST /api/v1/sensors/{sensorId}/readings
    //  Records a new sensor reading.
    //
    //  SIDE EFFECT: Updates the parent sensor's currentValue field
    //  so that GET /sensors/{id} always shows the latest value.
    //
    //  BUSINESS RULE: Sensors in MAINTENANCE or OFFLINE status
    //  cannot receive new readings.
    // ═══════════════════════════════════════════════════════════════
    @POST
    public Response addReading(SensorReading reading) {
        // Verify the sensor exists
        Sensor sensor = DataStore.getSensors().get(sensorId);
        if (sensor == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 404);
            error.put("message", "Sensor '" + sensorId + "' not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        // State constraint: block readings for unavailable sensors
        // SensorUnavailableExceptionMapper maps this to HTTP 403 Forbidden
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Cannot record reading: Sensor '" + sensorId +
                "' is currently in MAINTENANCE mode. It is physically disconnected."
            );
        }

        if ("OFFLINE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Cannot record reading: Sensor '" + sensorId +
                "' is OFFLINE. Reconnect the sensor before posting readings."
            );
        }

        // Auto-assign a unique ID if not provided
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }

        // Auto-assign timestamp if not provided
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Save the new reading to the historical log
        DataStore.getReadings().get(sensorId).add(reading);

        // SIDE EFFECT: Update the sensor's currentValue to the new reading
        // This ensures data consistency — GET /sensors/TEMP-001 will
        // always show the most recent measurement
        double previousValue = sensor.getCurrentValue();
        sensor.setCurrentValue(reading.getValue());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Reading recorded successfully. Sensor currentValue updated.");
        response.put("sensorId", sensorId);
        response.put("previousValue", previousValue);
        response.put("newValue", reading.getValue());
        response.put("data", reading);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }
}
