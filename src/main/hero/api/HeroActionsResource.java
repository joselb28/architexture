package hero.api;

import hero.application.*;
import hero.domain.EquipmentSlot;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

/**
 * Actions du héros (H6 à H10). Même @Path que HeroResource : si Jersey refuse la fusion,
 * collez ces méthodes dans HeroResource.
 */
@Path("/heroes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class HeroActionsResource {
    private final UseItemUseCase useItem;
    private final EquipItemUseCase equip;
    private final UnequipItemUseCase unequip;
    private final AddToInventoryUseCase addToInventory;
    private final AttackUseCase attack;

    public HeroActionsResource(UseItemUseCase useItem, EquipItemUseCase equip, UnequipItemUseCase unequip,
                               AddToInventoryUseCase addToInventory, AttackUseCase attack) {
        this.useItem = useItem;
        this.equip = equip;
        this.unequip = unequip;
        this.addToInventory = addToInventory;
        this.attack = attack;
    }

    @POST @Path("{heroId}/item-uses")
    public Response useItem(@PathParam("heroId") String heroId, EquipmentIdRequest body, @Context SecurityContext sc) {
        return Response.ok(useItem.execute(new ItemCommand(player(sc), heroId, equipmentId(body)))).build();
    }

    @PUT @Path("{heroId}/weapon")
    public Response equipWeapon(@PathParam("heroId") String heroId, EquipmentIdRequest body, @Context SecurityContext sc) {
        return Response.ok(equip.execute(new EquipCommand(player(sc), heroId, equipmentId(body), EquipmentSlot.WEAPON))).build();
    }

    @PUT @Path("{heroId}/armor")
    public Response equipArmor(@PathParam("heroId") String heroId, EquipmentIdRequest body, @Context SecurityContext sc) {
        return Response.ok(equip.execute(new EquipCommand(player(sc), heroId, equipmentId(body), EquipmentSlot.ARMOR))).build();
    }

    @DELETE @Path("{heroId}/weapon")
    public Response removeWeapon(@PathParam("heroId") String heroId, @Context SecurityContext sc) {
        return Response.ok(unequip.execute(new UnequipCommand(player(sc), heroId, EquipmentSlot.WEAPON))).build();
    }

    @DELETE @Path("{heroId}/armor")
    public Response removeArmor(@PathParam("heroId") String heroId, @Context SecurityContext sc) {
        return Response.ok(unequip.execute(new UnequipCommand(player(sc), heroId, EquipmentSlot.ARMOR))).build();
    }

    @POST @Path("{heroId}/inventory")
    public Response addItem(@PathParam("heroId") String heroId, EquipmentIdRequest body, @Context SecurityContext sc) {
        HeroSheetOutput sheet = addToInventory.execute(new ItemCommand(player(sc), heroId, equipmentId(body)));
        return Response.status(Response.Status.CREATED).entity(sheet).build();
    }

    @POST @Path("{heroId}/attacks")
    public Response attack(@PathParam("heroId") String heroId, AttackRequest body, @Context SecurityContext sc) {
        String target = body == null ? null : body.targetHeroId();
        return Response.ok(attack.execute(new AttackCommand(player(sc), heroId, target))).build();
    }

    private static String player(SecurityContext sc) { return sc.getUserPrincipal().getName(); }
    private static String equipmentId(EquipmentIdRequest body) { return body == null ? null : body.equipmentId(); }
}
