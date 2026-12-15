package hero.domain;

import equipment.domain.*;
import shared.domain.Ability;
import shared.domain.Dice;
import shared.domain.DiceExpression;
import shared.domain.DomainException;

import java.util.*;

public class Hero {
    public static final int MAX_INVENTORY = 10;
    public static final int MAX_LEVEL = 5;
    public static final int PROFICIENCY_BONUS = 2;
    private static final int[] XP_FOR_LEVEL = {0, 0, 300, 900, 2700, 6500}; // index = niveau
    private static final DiceExpression FISTS = DiceExpression.of(1, 4);

    private final String id;
    private final String playerId;
    private final String name;
    private final Species species;
    private final HeroClass heroClass;
    private final EnumMap<Ability, Integer> scores = new EnumMap<>(Ability.class);
    private final List<Equipment> inventory = new ArrayList<>();
    private int level = 1;
    private int experience = 0;
    private int maxHp;
    private int currentHp;
    private Weapon weapon;
    private Armor armor;

    private Hero(String id, String playerId, String name, Species species, HeroClass heroClass) {
        this.id = id;
        this.playerId = playerId;
        this.name = name;
        this.species = species;
        this.heroClass = heroClass;
    }

    /** Création (H1) : valide les valeurs, applique l'espèce (plafond 20), puis calcule les PV. */
    public static Hero create(String id, String playerId, String name, Species species, HeroClass heroClass,
                              Map<Ability, Integer> chosenScores, Weapon startingWeapon, Armor startingArmor) {
        if (name == null || species == null || heroClass == null || chosenScores == null) {
            throw DomainException.badRequest("INVALID_REQUEST", "Un champ obligatoire est absent.");
        }
        if (name.length() < 2 || name.length() > 30 || !name.matches("\\p{L}([\\p{L} ]*\\p{L})?")) {
            throw DomainException.unprocessable("INVALID_HERO_NAME",
                    "Le nom contient de 2 à 30 lettres et espaces, sans espace au début ni à la fin.");
        }
        Hero hero = new Hero(id, playerId, name, species, heroClass);
        for (Ability a : Ability.values()) {
            Integer chosen = chosenScores.get(a);
            if (chosen == null) throw DomainException.badRequest("INVALID_REQUEST", "Caractéristique absente : " + a);
            if (chosen < 3 || chosen > 18) {
                throw DomainException.unprocessable("INVALID_ABILITY_SCORE", "Chaque caractéristique doit valoir de 3 à 18.");
            }
            hero.scores.put(a, Math.min(20, chosen + species.bonus(a)));
        }
        hero.maxHp = Math.max(1, heroClass.baseHitPoints() + hero.modifier(Ability.CONSTITUTION));
        hero.currentHp = hero.maxHp;
        hero.weapon = startingWeapon;
        hero.armor = startingArmor;
        hero.inventory.add(startingWeapon);
        hero.inventory.add(startingArmor);
        return hero;
    }

    public static int modifierOf(int score) { return Math.floorDiv(score - 10, 2); }

    // ----- lecture -----
    public String id() { return id; }
    public String playerId() { return playerId; }
    public String name() { return name; }
    public Species species() { return species; }
    public HeroClass heroClass() { return heroClass; }
    public int level() { return level; }
    public int experience() { return experience; }
    public int maxHp() { return maxHp; }
    public int currentHp() { return currentHp; }
    public boolean isAlive() { return currentHp > 0; }
    public Weapon weapon() { return weapon; }
    public Armor armor() { return armor; }
    public List<Equipment> inventory() { return Collections.unmodifiableList(inventory); }
    public int score(Ability a) { return scores.get(a); }
    public int modifier(Ability a) { return modifierOf(scores.get(a)); }

    public int armorClass() {
        if (armor == null) return 10 + modifier(Ability.DEXTERITY);
        return armor.baseArmorClass() + (armor.ability() == null ? 0 : modifier(armor.ability()));
    }

    public Ability attackAbility() { return weapon == null ? Ability.STRENGTH : weapon.ability(); }
    public DiceExpression damageDice() { return weapon == null ? FISTS : weapon.damage(); }

    // ----- inventaire (H10) -----
    public void addToInventory(Equipment item) {
        if (!receive(item)) {
            throw DomainException.conflict("INVENTORY_FULL", "L'inventaire contient déjà " + MAX_INVENTORY + " objets.");
        }
    }

    /** @return false (sans erreur) si l'inventaire est plein : sert à la potion gagnée en combat. */
    public boolean receive(Equipment item) {
        if (inventory.size() >= MAX_INVENTORY) return false;
        inventory.add(item);
        return true;
    }

    // ----- équipement (H7, H8) -----
    public void equip(EquipmentSlot slot, Equipment item) {
        requireOwned(item);
        switch (slot) {
            case WEAPON -> {
                if (!(item instanceof Weapon w) || !heroClass.canUse(w)) throw notAllowed(item);
                weapon = w;
            }
            case ARMOR -> {
                if (!(item instanceof Armor a) || !heroClass.canUse(a)) throw notAllowed(item);
                armor = a;
            }
        }
    }

    /** L'objet retiré reste dans l'inventaire ; retirer ce qu'on ne porte pas n'est pas une erreur. */
    public void unequip(EquipmentSlot slot) {
        if (slot == EquipmentSlot.WEAPON) weapon = null; else armor = null;
    }

    // ----- potion (H6) -----
    /** @return les PV réellement récupérés */
    public int usePotion(Equipment item, Dice dice) {
        if (!isAlive()) throw DomainException.conflict("HERO_OUT_OF_COMBAT", "Un héros éliminé ne peut pas boire de potion.");
        requireOwned(item);
        if (!(item instanceof Potion potion)) {
            throw DomainException.unprocessable("ITEM_NOT_USABLE", item.name() + " ne s'utilise pas.");
        }
        int healed = Math.min(potion.healing().roll(dice), maxHp - currentHp);
        currentHp += healed;
        inventory.remove(item); // une seule copie, même si une partie du soin est perdue
        return healed;
    }

    // ----- combat, XP et niveaux (H4, H9) -----
    public void takeDamage(int damage) { currentHp = Math.max(0, currentHp - damage); }

    public void restoreHealth() { currentHp = maxHp; }

    public void gainExperience(int points) {
        experience += points;
        while (level < MAX_LEVEL && experience >= XP_FOR_LEVEL[level + 1]) {
            level++;
            int gain = Math.max(1, heroClass.baseHitPoints() / 2 + modifier(Ability.CONSTITUTION));
            maxHp += gain;
            currentHp += gain;
        }
    }

    private void requireOwned(Equipment item) {
        if (inventory.stream().noneMatch(e -> e.id().equals(item.id()))) {
            throw DomainException.conflict("ITEM_NOT_IN_INVENTORY", "Le héros ne possède pas " + item.name() + ".");
        }
    }

    private static DomainException notAllowed(Equipment item) {
        return DomainException.unprocessable("EQUIPMENT_NOT_ALLOWED", "Le héros ne peut pas porter " + item.name() + " ici.");
    }
}
