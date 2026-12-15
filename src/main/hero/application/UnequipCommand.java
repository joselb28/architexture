package hero.application;

import hero.domain.EquipmentSlot;

public record UnequipCommand(String playerId, String heroId, EquipmentSlot slot) { }
