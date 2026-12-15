package hero.domain;

import equipment.domain.*;

import java.util.Set;

public enum HeroClass {
    WARRIOR(12, "longsword", "chain-mail",
            Set.of("longsword", "axe", "mace", "dagger", "staff"), Set.of("leather-armor", "chain-mail")),
    RANGER(10, "bow", "leather-armor",
            Set.of("bow", "dagger", "longsword"), Set.of("leather-armor"));

    private final int baseHitPoints;
    private final String startingWeaponId;
    private final String startingArmorId;
    private final Set<String> allowedWeapons;
    private final Set<String> allowedArmors;

    HeroClass(int baseHitPoints, String startingWeaponId, String startingArmorId,
              Set<String> allowedWeapons, Set<String> allowedArmors) {
        this.baseHitPoints = baseHitPoints;
        this.startingWeaponId = startingWeaponId;
        this.startingArmorId = startingArmorId;
        this.allowedWeapons = allowedWeapons;
        this.allowedArmors = allowedArmors;
    }

    public int baseHitPoints() { return baseHitPoints; }
    public String startingWeaponId() { return startingWeaponId; }
    public String startingArmorId() { return startingArmorId; }

    public boolean canUse(Equipment equipment) {
        return switch (equipment) {
            case Weapon w -> allowedWeapons.contains(w.id());
            case Armor a -> allowedArmors.contains(a.id());
            case Potion p -> false;
        };
    }
}
