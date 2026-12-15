package hero.application;

public record AttackOutput(String attackerId, String targetId, int roll, int attackTotal, int targetArmorClass,
                           String outcome, int damage, HitPointsOutput targetHitPoints, boolean targetDefeated,
                           int experienceGained, EquipmentRef itemGained, String gameState) { }
