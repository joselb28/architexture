package equipment.infra;

import equipment.domain.*;
import shared.domain.Ability;
import shared.domain.DiceExpression;

import java.util.*;

/** Catalogue rempli au démarrage ; aucune route ne crée d'équipement. */
public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<String, Equipment> catalog = new LinkedHashMap<>();

    public InMemoryEquipmentRepository() {
        add(new Weapon("longsword", "Épée longue", DiceExpression.of(1, 8), Ability.STRENGTH));
        add(new Weapon("axe", "Hache", DiceExpression.of(1, 10), Ability.STRENGTH));
        add(new Weapon("mace", "Masse", DiceExpression.of(1, 6), Ability.STRENGTH));
        add(new Weapon("dagger", "Dague", DiceExpression.of(1, 4), Ability.DEXTERITY));
        add(new Weapon("bow", "Arc", DiceExpression.of(1, 8), Ability.DEXTERITY));
        add(new Weapon("staff", "Bâton", DiceExpression.of(1, 6), Ability.STRENGTH));
        add(new Armor("leather-armor", "Armure de cuir", ArmorCategory.LIGHT, 11, Ability.DEXTERITY));
        add(new Armor("chain-mail", "Armure de mailles", ArmorCategory.HEAVY, 16, null));
        add(new Potion(Potion.HEALING_POTION_ID, "Potion de soin", new DiceExpression(2, 4, 2)));
    }

    private void add(Equipment e) { catalog.put(e.id(), e); }

    @Override public List<Equipment> findAll() { return List.copyOf(catalog.values()); }
    @Override public Optional<Equipment> findById(String id) { return Optional.ofNullable(id == null ? null : catalog.get(id)); }
}
