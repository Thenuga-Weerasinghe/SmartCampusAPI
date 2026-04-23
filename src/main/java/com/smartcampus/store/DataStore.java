package com.smartcampus.store;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DataStore — the in-memory "database" for the Smart Campus API.
 *
 * WHY ConcurrentHashMap?
 * A regular HashMap is not thread-safe. In a web server, MULTIPLE requests
 * can arrive simultaneously (multi-threading). ConcurrentHashMap handles
 * concurrent reads and writes safely without data corruption.
 */
public class DataStore {

    // ─── The three "tables" ───────────────────────────────────────────
    // Key = room ID (e.g. "LIB-301"), Value = Room object
    private static final Map<String, Room> rooms = new ConcurrentHashMap<>();

    // Key = sensor ID (e.g. "TEMP-001"), Value = Sensor object
    private static final Map<String, Sensor> sensors = new ConcurrentHashMap<>();

    // Key = sensor ID, Value = list of all readings for that sensor
    private static final Map<String, List<SensorReading>> readings = new ConcurrentHashMap<>();

    // ─── Static initializer: pre-load sample data ────────────────────
    // This block runs ONCE when the class is first loaded by the JVM.
    // It gives us some data to work with from the start.
    static {
        // --- Create Rooms ---
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Science Lab", 30);
        Room r3 = new Room("HALL-A", "Main Lecture Hall", 200);
        Room r4 = new Room("CAFE-1", "Campus Cafeteria", 120);

        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);
        rooms.put(r4.getId(), r4);

        // --- Create Sensors and Link to Rooms ---

        // Sensor in Library
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        r1.getSensorIds().add(s1.getId());
        sensors.put(s1.getId(), s1);
        readings.put(s1.getId(), new ArrayList<>());

        // Sensor in Computer Lab
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 450.0, "LAB-101");
        r2.getSensorIds().add(s2.getId());
        sensors.put(s2.getId(), s2);
        readings.put(s2.getId(), new ArrayList<>());

        // Sensor in Library — currently under maintenance
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LIB-301");
        r1.getSensorIds().add(s3.getId());
        sensors.put(s3.getId(), s3);
        readings.put(s3.getId(), new ArrayList<>());

        // Sensor in Lecture Hall
        Sensor s4 = new Sensor("TEMP-002", "Temperature", "ACTIVE", 19.0, "HALL-A");
        r3.getSensorIds().add(s4.getId());
        sensors.put(s4.getId(), s4);
        readings.put(s4.getId(), new ArrayList<>());

        // Sensor in Cafeteria — offline
        Sensor s5 = new Sensor("CO2-002", "CO2", "OFFLINE", 0.0, "CAFE-1");
        r4.getSensorIds().add(s5.getId());
        sensors.put(s5.getId(), s5);
        readings.put(s5.getId(), new ArrayList<>());
    }

    // ─── Public accessors ─────────────────────────────────────────────
    // Resources call these static methods to access shared data.

    public static Map<String, Room> getRooms() {
        return rooms;
    }

    public static Map<String, Sensor> getSensors() {
        return sensors;
    }

    public static Map<String, List<SensorReading>> getReadings() {
        return readings;
    }
}
