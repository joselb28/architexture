package hero.application;

import equipment.domain.Equipment;
import hero.domain.Hero;
import shared.domain.Ability;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class HeroSheetMapper {
    public HeroSheetOutput toOutput(Hero hero) {
        Map<String, HeroSheetOutput.AbilityOutput> abilities = new LinkedHashMap<>();
        for (Ability a : Ability.values()) {
            abilities.put(a.name().toLowerCase(Locale.ROOT),
                    new HeroSheetOutput.AbilityOutput(hero.score(a), hero.modifier(a)));
        }
        return new HeroSheetOutput(hero.id(), hero.playerId(), hero.name(), hero.species().name(),
                hero.heroClass().name(), hero.level(), hero.experience(), abilities,
                new HitPointsOutput(hero.currentHp(), hero.maxHp()),
                hero.weapon() == null ? null : ref(hero.weapon()),
                hero.armor() == null ? null : ref(hero.armor()),
                hero.inventory().stream().map(this::ref).toList());
    }

    EquipmentRef ref(Equipment e) { return new EquipmentRef(e.id(), e.name()); }
}
