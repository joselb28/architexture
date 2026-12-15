package hero.application;

import hero.domain.EquipmentSlot;

public record EquipCommand(String playerId, String heroId, String equipmentId, EquipmentSlot slot) { }
