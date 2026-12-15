package hero.fixtures;

import equipment.domain.*;
import equipment.infra.InMemoryEquipmentRepository;
import hero.domain.*;
import shared.domain.Ability;

import java.util.EnumMap;
import java.util.Map;

public final class HeroFixtures {
    public static final EquipmentRepository EQUIPMENT = new InMemoryEquipmentRepository();

    private HeroFixtures() { }

    public static Equipment item(String id) { return EQUIPMENT.findById(id).orElseThrow(); }

    public static Map<Ability, Integer> scores(int str, int dex, int con, int in, int wis, int cha) {
        Map<Ability, Integer> m = new EnumMap<>(Ability.class);
        m.put(Ability.STRENGTH, str); m.put(Ability.DEXTERITY, dex); m.put(Ability.CONSTITUTION, con);
        m.put(Ability.INTELLIGENCE, in); m.put(Ability.WISDOM, wis); m.put(Ability.CHARISMA, cha);
        return m;
    }

    /** Thorin, Nain Guerrier : Force 16 (+3), Constitution 16 (+3), 15 PV, CA 16. */
    public static Hero thorin() {
        return Hero.create("h-3", "p-1", "Thorin", Species.DWARF, HeroClass.WARRIOR, scores(15, 12, 14, 8, 10, 10),
                (Weapon) item("longsword"), (Armor) item("chain-mail"));
    }

    /** Eldrin, Elfe Rôdeur : Dextérité 16 (+3), 10 PV, CA 14 (cuir). */
    public static Hero eldrin() {
        return Hero.create("h-8", "p-2", "Eldrin", Species.ELF, HeroClass.RANGER, scores(10, 14, 10, 10, 10, 10),
                (Weapon) item("bow"), (Armor) item("leather-armor"));
    }
}
