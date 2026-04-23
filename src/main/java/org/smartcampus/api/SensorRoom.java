package org.smartcampus.api;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorRoom {

    @GET
    public List<Room> getAllRooms() {
        throw new RuntimeException("Test");
//        return new ArrayList<>(DataStore.getRooms().values());
    }

    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRooms().get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Room not found\"}")
                    .build();
        }
        return Response.ok(room).build();
    }

    @POST
    public Response createRoom(Room newRoom, @Context UriInfo uriInfo) {
        if (DataStore.getRooms().containsKey(newRoom.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"Room with this ID already exists\"}")
                    .build();
        }

        DataStore.getRooms().put(newRoom.getId(), newRoom);

        URI location = uriInfo.getAbsolutePathBuilder().path(newRoom.getId()).build();
        return Response.created(location).entity(newRoom).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRooms().get(roomId);

        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Room not found\"}")
                    .build();
        }

        // Enforce business constraint: Room cannot be deleted if sensors are active
        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new ApiErrorHandlers.RoomNotEmptyException("Cannot delete room: active sensors are still assigned to it.");
        }

        DataStore.getRooms().remove(roomId);
        return Response.noContent().build();
    }
}