package equipment.application;

/** Les champs qui ne concernent pas le type de l'équipement valent null. */
public record EquipmentOutput(String id, String name, String type, String damageDie, String ability,
                              String category, Integer baseArmorClass, String healing) { }
