package hero.application;

import equipment.domain.Equipment;
import equipment.domain.EquipmentRepository;
import hero.domain.Hero;
import hero.domain.HeroRepository;
import shared.domain.Dice;

/** H6 : boire une potion de soin. */
public class UseItemUseCase {
    private final HeroRepository heroes;
    private final EquipmentRepository equipments;
    private final Dice dice;

    public UseItemUseCase(HeroRepository heroes, EquipmentRepository equipments, Dice dice) {
        this.heroes = heroes;
        this.equipments = equipments;
        this.dice = dice;
    }

    public UseItemOutput execute(ItemCommand command) {
        Lookups.requireField(command.equipmentId());
        Hero hero = Lookups.ownedHero(heroes, command.heroId(), command.playerId());
        Equipment item = Lookups.equipment(equipments, command.equipmentId());
        int healed = hero.usePotion(item, dice);
        heroes.save(hero);
        return new UseItemOutput(item.id(), healed, new HitPointsOutput(hero.currentHp(), hero.maxHp()));
    }
}
