package equipment.api;

import equipment.application.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/equipment")
@Produces(MediaType.APPLICATION_JSON)
public class EquipmentResource {
    private final ListEquipmentUseCase listUseCase;
    private final GetEquipmentUseCase getUseCase;

    public EquipmentResource(ListEquipmentUseCase listUseCase, GetEquipmentUseCase getUseCase) {
        this.listUseCase = listUseCase;
        this.getUseCase = getUseCase;
    }

    @GET
    public Response list() {
        return Response.ok(listUseCase.execute()).build();
    }

    @GET
    @Path("{equipmentId}")
    public Response get(@PathParam("equipmentId") String equipmentId) {
        return Response.ok(getUseCase.execute(new GetEquipmentQuery(equipmentId))).build();
    }
}
