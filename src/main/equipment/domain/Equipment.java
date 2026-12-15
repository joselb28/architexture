package equipment.domain;

public sealed interface Equipment permits Weapon, Armor, Potion {
    String id();
    String name();
}
