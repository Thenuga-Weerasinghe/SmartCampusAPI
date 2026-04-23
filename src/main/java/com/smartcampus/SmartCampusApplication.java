package com.smartcampus;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

// @ApplicationPath sets the root URL for the entire API
// All resource paths are relative to this
// So @Path("rooms") becomes reachable at /api/v1/rooms
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    // Jersey's package scanning (set in Main.java) automatically
    // discovers and registers all @Path and @Provider classes.
    // This class serves as the formal JAX-RS application declaration.
}
