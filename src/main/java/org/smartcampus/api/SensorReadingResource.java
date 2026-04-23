package org.smartcampus.api;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Class level path mapping omitted to function as a sub-resource
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public Response getReadings() {
        List<SensorReading> history = DataStore.getSensorReadings().getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(history).build();
    }

    @POST
    public Response addReading(SensorReading newReading, @Context UriInfo uriInfo) {
        Sensor parentSensor = DataStore.getSensors().get(sensorId);

        if (parentSensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Parent sensor not found.\"}")
                    .build();
        }

        // Prevent data entry if sensor hardware is offline
        if ("MAINTENANCE".equalsIgnoreCase(parentSensor.getStatus())) {
            throw new ApiErrorHandlers.SensorUnavailableException("Sensor is physically disconnected and cannot accept new readings.");
        }

        DataStore.getSensorReadings().putIfAbsent(sensorId, new CopyOnWriteArrayList<>());
        DataStore.getSensorReadings().get(sensorId).add(newReading);

        // Synchronize parent sensor state with the latest telemetry value
        parentSensor.setCurrentValue(newReading.getValue());

        URI location = uriInfo.getAbsolutePathBuilder().path(newReading.getId()).build();
        return Response.created(location).entity(newReading).build();
    }
}