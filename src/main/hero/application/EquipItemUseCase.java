package hero.application;

import equipment.domain.Equipment;
import equipment.domain.EquipmentRepository;
import hero.domain.Hero;
import hero.domain.HeroRepository;

/** H7 : équiper une arme ou une armure de son inventaire. */
public class EquipItemUseCase {
    private final HeroRepository heroes;
    private final EquipmentRepository equipments;
    private final HeroSheetMapper mapper;

    public EquipItemUseCase(HeroRepository heroes, EquipmentRepository equipments, HeroSheetMapper mapper) {
        this.heroes = heroes;
        this.equipments = equipments;
        this.mapper = mapper;
    }

    public HeroSheetOutput execute(EquipCommand command) {
        Lookups.requireField(command.equipmentId());
        Hero hero = Lookups.ownedHero(heroes, command.heroId(), command.playerId());
        Equipment item = Lookups.equipment(equipments, command.equipmentId());
        hero.equip(command.slot(), item);
        heroes.save(hero);
        return mapper.toOutput(hero);
    }
}
