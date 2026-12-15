package equipment.application;

import equipment.domain.*;

public class EquipmentOutputMapper {
    public EquipmentOutput toOutput(Equipment equipment) {
        return switch (equipment) {
            case Weapon w -> new EquipmentOutput(w.id(), w.name(), "WEAPON", w.damage().toString(),
                    w.ability().name(), null, null, null);
            case Armor a -> new EquipmentOutput(a.id(), a.name(), "ARMOR", null,
                    a.ability() == null ? null : a.ability().name(), a.category().name(), a.baseArmorClass(), null);
            case Potion p -> new EquipmentOutput(p.id(), p.name(), "POTION", null, null, null, null,
                    p.healing().toString());
        };
    }
}
