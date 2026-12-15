package hero.domain;

import shared.domain.Ability;

import java.util.Map;

public enum Species {
    HUMAN(Map.of(Ability.STRENGTH, 1, Ability.DEXTERITY, 1, Ability.CONSTITUTION, 1,
            Ability.INTELLIGENCE, 1, Ability.WISDOM, 1, Ability.CHARISMA, 1)),
    ELF(Map.of(Ability.DEXTERITY, 2, Ability.INTELLIGENCE, 1)),
    DWARF(Map.of(Ability.CONSTITUTION, 2, Ability.STRENGTH, 1)),
    ORC(Map.of(Ability.STRENGTH, 2, Ability.CONSTITUTION, 1, Ability.INTELLIGENCE, -1));

    private final Map<Ability, Integer> bonuses;

    Species(Map<Ability, Integer> bonuses) { this.bonuses = bonuses; }

    public int bonus(Ability ability) { return bonuses.getOrDefault(ability, 0); }
}
