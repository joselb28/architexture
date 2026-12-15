package hero.application;

import equipment.domain.Equipment;
import equipment.domain.EquipmentRepository;
import hero.domain.Hero;
import hero.domain.HeroRepository;

/** H10 (provisoire) : ajouter un équipement du catalogue à l'inventaire. */
public class AddToInventoryUseCase {
    private final HeroRepository heroes;
    private final EquipmentRepository equipments;
    private final HeroSheetMapper mapper;

    public AddToInventoryUseCase(HeroRepository heroes, EquipmentRepository equipments, HeroSheetMapper mapper) {
        this.heroes = heroes;
        this.equipments = equipments;
        this.mapper = mapper;
    }

    public HeroSheetOutput execute(ItemCommand command) {
        Lookups.requireField(command.equipmentId());
        Hero hero = Lookups.ownedHero(heroes, command.heroId(), command.playerId());
        Equipment item = Lookups.equipment(equipments, command.equipmentId());
        hero.addToInventory(item);
        heroes.save(hero);
        return mapper.toOutput(hero);
    }
}
