package com.smartcampus.model;

public class Sensor {

    private String id;            // e.g. "TEMP-001"
    private String type;          // e.g. "Temperature", "CO2", "Occupancy"
    private String status;        // "ACTIVE", "MAINTENANCE", or "OFFLINE"
    private double currentValue;  // Most recent reading, e.g. 22.5
    private String roomId;        // Which room this sensor belongs to, e.g. "LIB-301"

    // No-arg constructor — required by Jackson
    public Sensor() {}

    // Convenience constructor
    public Sensor(String id, String type, String status, double currentValue, String roomId) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.currentValue = currentValue;
        this.roomId = roomId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getCurrentValue() { return currentValue; }
    public void setCurrentValue(double currentValue) { this.currentValue = currentValue; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
}
