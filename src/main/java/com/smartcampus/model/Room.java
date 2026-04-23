package com.smartcampus.model;

import java.util.ArrayList;
import java.util.List;

public class Room {

    private String id;        // e.g. "LIB-301"
    private String name;      // e.g. "Library Quiet Study"
    private int capacity;     // e.g. 50
    private List<String> sensorIds = new ArrayList<>();  // e.g. ["TEMP-001", "OCC-001"]

    // ─── No-arg constructor (REQUIRED by Jackson for deserialization) ─
    // When Jackson reads JSON like {"id":"LIB-301",...}, it first calls
    // this constructor, then calls setId("LIB-301"), etc.
    public Room() {}

    // ─── Convenience constructor for creating sample data ─────────────
    public Room(String id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    // ─── Getters and Setters ──────────────────────────────────────────
    // Jackson calls getters when converting Java → JSON
    // Jackson calls setters when converting JSON → Java

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public List<String> getSensorIds() { return sensorIds; }
    public void setSensorIds(List<String> sensorIds) { this.sensorIds = sensorIds; }
}
