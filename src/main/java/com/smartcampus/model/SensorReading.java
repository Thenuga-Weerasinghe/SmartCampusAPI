package com.smartcampus.model;

import java.util.UUID;

public class SensorReading {

    private String id;        // Unique ID for this reading event, e.g. "a3f9-..."
    private long timestamp;   // Epoch milliseconds when reading was captured
    private double value;     // The actual measured value, e.g. 23.7 (degrees)

    // No-arg constructor — required by Jackson
    public SensorReading() {}

    // Convenience constructor that auto-generates ID and timestamp
    public SensorReading(double value) {
        this.id = UUID.randomUUID().toString();   // Auto-generate unique ID
        this.timestamp = System.currentTimeMillis(); // Current time in ms
        this.value = value;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}
