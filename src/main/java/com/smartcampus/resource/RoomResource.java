package com.smartcampus.resource;

import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;
import com.smartcampus.store.DataStore;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// @Path("/rooms") — all methods here handle /api/v1/rooms
// @Produces — by default, all methods return JSON
// @Consumes — by default, all methods accept JSON input
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    // ═══════════════════════════════════════════════════════════════
    //  GET /api/v1/rooms
    //  Returns a list of ALL rooms in the system
    // ═══════════════════════════════════════════════════════════════
    @GET
    public Response getAllRooms() {
        // Get all rooms from DataStore and put them in a list
        List<Room> roomList = new ArrayList<>(DataStore.getRooms().values());

        // Build structured JSON response
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("count", roomList.size());
        response.put("data", roomList);

        return Response.ok(response).build(); // HTTP 200
    }

    // ═══════════════════════════════════════════════════════════════
    //  POST /api/v1/rooms
    //  Creates a new room. The request body must be JSON like:
    //  { "id": "ENG-101", "name": "Engineering Lab", "capacity": 40 }
    // ═══════════════════════════════════════════════════════════════
    @POST
    public Response createRoom(Room room) {
        // Jackson automatically converts the JSON body to a Room object
        if (room == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 400);
            error.put("message", "Request body is missing or invalid JSON.");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }
        // Validation: ID is required
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 400);
            error.put("message", "Room 'id' field is required and cannot be empty.");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        // Validation: prevent duplicate rooms
        if (DataStore.getRooms().containsKey(room.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 409);
            error.put("message", "A room with ID '" + room.getId() + "' already exists.");
            return Response.status(Response.Status.CONFLICT).entity(error).build();
        }

        // Ensure sensorIds list is initialized (not null)
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }

        // Save to DataStore
        DataStore.getRooms().put(room.getId(), room);

        // Return HTTP 201 Created with the created room
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Room '" + room.getId() + "' created successfully.");
        response.put("data", room);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  GET /api/v1/rooms/{roomId}
    //  {roomId} is a PATH PARAMETER — e.g. /rooms/LIB-301
    //  @PathParam("roomId") extracts "LIB-301" from the URL
    // ═══════════════════════════════════════════════════════════════
    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRooms().get(roomId);

        if (room == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 404);
            error.put("message", "Room with ID '" + roomId + "' was not found.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", room);
        return Response.ok(response).build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  DELETE /api/v1/rooms/{roomId}
    //
    //  BUSINESS RULE: A room cannot be deleted if it has sensors.
    //  Why? Deleting a room with sensors would create "orphan sensors"
    //  — sensors pointing to a room that no longer exists.
    //  This is called a "referential integrity" constraint.
    // ═══════════════════════════════════════════════════════════════
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRooms().get(roomId);

        // Case 1: Room doesn't exist
        // This is IDEMPOTENT — the end state (room doesn't exist) is the same
        // whether the room never existed or was already deleted.
        if (room == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("code", 404);
            error.put("message", "Room '" + roomId + "' not found. It may have already been deleted.");
            return Response.status(Response.Status.NOT_FOUND).entity(error).build();
        }

        // Case 2: Room has sensors — BLOCK THE DELETION
        // Throw custom exception — RoomNotEmptyExceptionMapper handles this
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                "Room '" + roomId + "' cannot be deleted. It has " +
                room.getSensorIds().size() + " sensor(s) still assigned: " +
                room.getSensorIds().toString() +
                ". Decommission all sensors first."
            );
        }

        // Case 3: Room exists and is empty — safe to delete
        DataStore.getRooms().remove(roomId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Room '" + roomId + "' has been successfully decommissioned.");
        return Response.ok(response).build();
    }
}
