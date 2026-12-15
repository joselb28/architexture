package equipment.domain;

import shared.domain.DiceExpression;

public record Potion(String id, String name, DiceExpression healing) implements Equipment {
    public static final String HEALING_POTION_ID = "healing-potion";
}
