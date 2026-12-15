package equipment.domain;

import shared.domain.Ability;

/** ability = caractéristique dont le modificateur s'ajoute à la CA de base (null si aucune). */
public record Armor(String id, String name, ArmorCategory category, int baseArmorClass, Ability ability) implements Equipment { }
