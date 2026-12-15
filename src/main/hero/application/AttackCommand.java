package hero.application;

public record AttackCommand(String playerId, String heroId, String targetHeroId) { }
