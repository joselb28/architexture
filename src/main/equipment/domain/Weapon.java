package equipment.domain;

import shared.domain.Ability;
import shared.domain.DiceExpression;

public record Weapon(String id, String name, DiceExpression damage, Ability ability) implements Equipment { }
