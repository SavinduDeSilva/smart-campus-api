package org.smartcampus.api;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

// Defines the base URI path for all API endpoints
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
}