package org.smartcampus.api;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    @POST
    public Response registerSensor(Sensor newSensor, @Context UriInfo uriInfo) {
        Room parentRoom = DataStore.getRooms().get(newSensor.getRoomId());

        // Validate foreign key constraint against the room store
        if (parentRoom == null) {
            throw new ApiErrorHandlers.LinkedResourceNotFoundException("Linked Room ID does not exist.");
        }

        if (DataStore.getSensors().containsKey(newSensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"Sensor with this ID already exists\"}")
                    .build();
        }

        DataStore.getSensors().put(newSensor.getId(), newSensor);
        parentRoom.getSensorIds().add(newSensor.getId());

        URI location = uriInfo.getAbsolutePathBuilder().path(newSensor.getId()).build();
        return Response.created(location).entity(newSensor).build();
    }

    @GET
    public Response getSensors(@QueryParam("type") String type) {
        List<Sensor> allSensors = new ArrayList<>(DataStore.getSensors().values());

        // Apply filtering if the query parameter is present
        if (type != null && !type.trim().isEmpty()) {
            List<Sensor> filteredSensors = new ArrayList<>();
            for (Sensor sensor : allSensors) {
                if (type.equalsIgnoreCase(sensor.getType())) {
                    filteredSensors.add(sensor);
                }
            }
            return Response.ok(filteredSensors).build();
        }

        return Response.ok(allSensors).build();
    }

    // Sub-resource locator delegating telemetry endpoints to SensorReadingResource
    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}